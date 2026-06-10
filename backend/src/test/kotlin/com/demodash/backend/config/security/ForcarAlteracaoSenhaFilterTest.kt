package com.demodash.backend.config.security

import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import jakarta.servlet.FilterChain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.http.HttpStatus
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("ForcarAlteracaoSenhaFilter")
class ForcarAlteracaoSenhaFilterTest {
    @Mock private lateinit var responder: AuthErrorResponder

    private lateinit var filter: ForcarAlteracaoSenhaFilter

    @BeforeEach
    fun setup() {
        filter = ForcarAlteracaoSenhaFilter(responder)
        SecurityContextHolder.clearContext()
    }

    @AfterEach
    fun teardown() {
        SecurityContextHolder.clearContext()
    }

    private fun principal(deveAlterarSenha: Boolean) =
        UsuarioPrincipal(
            usuarioId = UUID.randomUUID(),
            usuarioUsername = "usuario",
            usuarioEmail = "usuario@test.com",
            membroId = null,
            superuser = false,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = deveAlterarSenha,
            passwordHash = "HASH",
            grantedAuthorities = emptyList(),
        )

    private fun authenticate(principal: UsuarioPrincipal) {
        val auth = UsernamePasswordAuthenticationToken(principal, null, principal.authorities)
        SecurityContextHolder.getContext().authentication = auth
    }

    private fun mockRequest(
        method: String,
        servletPath: String,
        requestURI: String = servletPath,
    ): MockHttpServletRequest {
        val request = MockHttpServletRequest(method, requestURI)
        request.servletPath = servletPath
        return request
    }

    @Test
    @DisplayName("Deve permitir PUT /v1/auth/alterar-senha mesmo com deveAlterarSenha=true")
    fun `deve permitir PUT alterar-senha mesmo com deveAlterarSenha true`() {
        authenticate(principal(deveAlterarSenha = true))
        val request = mockRequest("PUT", "/v1/auth/alterar-senha")
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        verify(responder, never()).respond(any(), any(), any(), any(), anyOrNull())
    }

    @Test
    @DisplayName("Deve permitir POST /v1/auth/logout mesmo com deveAlterarSenha=true")
    fun `deve permitir POST logout mesmo com deveAlterarSenha true`() {
        authenticate(principal(deveAlterarSenha = true))
        val request = mockRequest("POST", "/v1/auth/logout")
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        verify(responder, never()).respond(any(), any(), any(), any(), anyOrNull())
    }

    @Test
    @DisplayName("Deve permitir GET /v1/me mesmo com deveAlterarSenha=true")
    fun `deve permitir GET me mesmo com deveAlterarSenha true`() {
        authenticate(principal(deveAlterarSenha = true))
        val request = mockRequest("GET", "/v1/me")
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        verify(responder, never()).respond(any(), any(), any(), any(), anyOrNull())
    }

    @Test
    @DisplayName("Deve retornar 403 SENHA_EXPIRADA para rota não-whitelisted quando deveAlterarSenha=true")
    fun `deve retornar 403 SENHA_EXPIRADA para rota nao-whitelisted com deveAlterarSenha true`() {
        authenticate(principal(deveAlterarSenha = true))
        val request = mockRequest("GET", "/v1/usuarios")
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain, never()).doFilter(any(), any())
        verify(responder).respond(
            eq(response),
            eq(HttpStatus.FORBIDDEN),
            eq("SENHA_EXPIRADA"),
            any(),
            anyOrNull(),
        )
    }

    @Test
    @DisplayName("Deve permitir rota não-whitelisted quando deveAlterarSenha=false")
    fun `deve permitir rota nao-whitelisted quando deveAlterarSenha false`() {
        authenticate(principal(deveAlterarSenha = false))
        val request = mockRequest("GET", "/v1/usuarios")
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        verify(responder, never()).respond(any(), any(), any(), any(), anyOrNull())
    }

    @Test
    @DisplayName("Deve permitir requisição anônima (sem autenticação)")
    fun `deve permitir requisicao anonima sem autenticacao`() {
        val request = mockRequest("GET", "/v1/usuarios")
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        verify(responder, never()).respond(any(), any(), any(), any(), anyOrNull())
    }

    @Test
    @DisplayName("Deve permitir endpoint whitelisted mesmo quando requestURI contém parâmetros de caminho")
    fun `deve permitir endpoint whitelisted com parametros de caminho no requestURI`() {
        // O servlet container normaliza o requestURI em servletPath removendo path parameters (;key=value).
        // Com requestURI, "PUT /v1/auth/alterar-senha;jsessionid=abc" não estaria na whitelist e seria
        // bloqueado indevidamente. Com servletPath, o match é feito contra o caminho limpo.
        authenticate(principal(deveAlterarSenha = true))
        val request =
            mockRequest(
                method = "PUT",
                servletPath = "/v1/auth/alterar-senha",
                requestURI = "/v1/auth/alterar-senha;jsessionid=abc123",
            )
        val response = MockHttpServletResponse()
        val chain = mock<FilterChain>()

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        verify(responder, never()).respond(any(), any(), any(), any(), anyOrNull())
    }
}
