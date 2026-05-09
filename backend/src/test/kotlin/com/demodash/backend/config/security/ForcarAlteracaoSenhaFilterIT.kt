package com.demodash.backend.config.security

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("ForcarAlteracaoSenhaFilter")
class ForcarAlteracaoSenhaFilterIT : BaseIntegrationTest() {
    @Autowired private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    companion object {
        private const val USER_EMAIL = "forcar@test.com"
        private const val USER_PASSWORD = "Senha123456"
        private const val NEW_PASSWORD = "NovaSenha123"
        private const val ME_URL = "/v1/me"
        private const val LOGOUT_URL = "/v1/auth/logout"
        private const val ALTERAR_SENHA_URL = "/v1/auth/alterar-senha"
    }

    private lateinit var authHeaders: HttpHeaders
    private lateinit var usuarioUrl: String

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.email.set(USER_EMAIL)
            it.password.set(USER_PASSWORD)
        }
        // Força deveAlterarSenha=true diretamente no banco
        val entity = usuarioJpaRepository.findByEmailIgnoreCase(USER_EMAIL)!!
        usuarioJpaRepository.save(entity.copy(deveAlterarSenha = true))
        usuarioUrl = "/v1/usuarios/${entity.username}"

        authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
    }

    @Nested
    @DisplayName("Com deveAlterarSenha=true")
    inner class ComDeveAlterarSenha {
        @Test
        @DisplayName("403: Deve bloquear acesso a rota arbitrária com SENHA_EXPIRADA")
        fun `deve bloquear acesso a rota arbitraria com SENHA_EXPIRADA`() {
            val response =
                restTemplate.exchange(
                    usuarioUrl,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("SENHA_EXPIRADA")
        }

        @Test
        @DisplayName("200: Deve permitir GET /v1/me (whitelisted)")
        fun `deve permitir GET me whitelisted`() {
            val response =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("204: Deve permitir PUT /v1/auth/alterar-senha (whitelisted)")
        fun `deve permitir PUT alterar-senha whitelisted`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("204: Deve permitir POST /v1/auth/logout (whitelisted)")
        fun `deve permitir POST logout whitelisted`() {
            val response =
                restTemplate.exchange(
                    LOGOUT_URL,
                    HttpMethod.POST,
                    HttpEntity<Void>(authHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }
    }

    @Nested
    @DisplayName("Após alterar senha")
    inner class AposAlterarSenha {
        private fun alterarSenhaEObterNovasSessao(): HttpHeaders {
            val alterarBody = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val alterarResponse =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(alterarBody, authHeaders),
                    Void::class.java,
                )
            assertThat(alterarResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
            val newSessionCookieHeader = alterarResponse.headers.getFirst(HttpHeaders.SET_COOKIE)!!
            val newSessionCookie = newSessionCookieHeader.split(";").first().trim()
            return HttpHeaders().apply { add(HttpHeaders.COOKIE, newSessionCookie) }
        }

        @Test
        @DisplayName("Deve liberar acesso a rota não-whitelisted após alterar senha (SecurityContext atualizado)")
        fun `deve liberar acesso a rota nao-whitelisted apos alterar senha`() {
            val newHeaders = alterarSenhaEObterNovasSessao()

            // /v1/usuarios/{username} não está na whitelist — seria bloqueado com 403 SENHA_EXPIRADA
            // se o SecurityContext ainda tivesse deveAlterarSenha=true.
            val response =
                restTemplate.exchange(
                    usuarioUrl,
                    HttpMethod.GET,
                    HttpEntity<Void>(newHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("GET /v1/me deve retornar deveAlterarSenha=false na nova sessão")
        fun `GET me deve retornar deveAlterarSenha false na nova sessao`() {
            val newHeaders = alterarSenhaEObterNovasSessao()

            val meResponse =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(newHeaders),
                    MeResponse::class.java,
                )

            assertThat(meResponse.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(meResponse.body!!.deveAlterarSenha).isFalse()
        }
    }
}
