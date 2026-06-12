package com.demodash.backend.config.security

import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import org.aopalliance.intercept.MethodInvocation
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.UUID
import java.util.function.Supplier

@ExtendWith(MockitoExtension::class)
@DisplayName("SuperuserAwareMethodSecurityExpressionHandler")
class SuperuserAwareMethodSecurityExpressionHandlerTest {
    @Mock private lateinit var invocation: MethodInvocation

    private val targetObject = Any()

    private lateinit var handler: SuperuserAwareMethodSecurityExpressionHandler

    @BeforeEach
    fun setup() {
        handler = SuperuserAwareMethodSecurityExpressionHandler()
        // MethodSecurityEvaluationContext.<init> chama invocation.getThis() e invocation.getMethod()
        // para resolver o método específico via AopProxyUtils; ambos precisam ser não-nulos.
        whenever(invocation.getThis()).thenReturn(targetObject)
        whenever(invocation.method).thenReturn(Any::class.java.getMethod("toString"))
    }

    private fun createRoot(auth: Authentication): MethodSecurityExpressionOperations {
        val context = handler.createEvaluationContext(Supplier { auth }, invocation)
        return context.rootObject.value as MethodSecurityExpressionOperations
    }

    private fun superuserPrincipal() =
        UsuarioPrincipal(
            usuarioId = UUID.randomUUID(),
            usuarioUsername = "admin",
            usuarioEmail = "admin@test.com",
            membroId = null,
            superuser = true,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            passwordHash = "hash",
            grantedAuthorities = emptyList(),
        )

    private fun regularPrincipal(vararg authorities: String) =
        UsuarioPrincipal(
            usuarioId = UUID.randomUUID(),
            usuarioUsername = "user",
            usuarioEmail = "user@test.com",
            membroId = null,
            superuser = false,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            passwordHash = "hash",
            grantedAuthorities = authorities.map { SimpleGrantedAuthority(it) },
        )

    @Test
    @DisplayName("Superuser deve ter todas as authorities retornando true")
    fun `superuser deve ter todas as authorities retornando true`() {
        val auth = UsernamePasswordAuthenticationToken(superuserPrincipal(), null, emptyList())
        val root = createRoot(auth)

        assertThat(root.hasAuthority("QUALQUER:COISA")).isTrue()
        assertThat(root.hasAuthority("ROLE:DELETAR")).isTrue()
        assertThat(root.hasAuthority("PERMISSAO_INEXISTENTE")).isTrue()
    }

    @Test
    @DisplayName("Superuser deve ter hasAnyAuthority retornando true")
    fun `superuser deve ter hasAnyAuthority retornando true`() {
        val auth = UsernamePasswordAuthenticationToken(superuserPrincipal(), null, emptyList())
        val root = createRoot(auth)

        assertThat(root.hasAnyAuthority("A", "B", "C")).isTrue()
    }

    @Test
    @DisplayName("Usuário comum deve ter hasAuthority delegado corretamente")
    fun `usuario comum deve ter hasAuthority delegado corretamente`() {
        val principal = regularPrincipal("USUARIO:LISTAR")
        val auth = UsernamePasswordAuthenticationToken(principal, null, principal.authorities)
        val root = createRoot(auth)

        assertThat(root.hasAuthority("USUARIO:LISTAR")).isTrue()
        assertThat(root.hasAuthority("ROLE:CRIAR")).isFalse()
    }

    @Test
    @DisplayName("Usuário comum sem authorities não deve ter acesso")
    fun `usuario comum sem authorities nao deve ter acesso`() {
        val principal = regularPrincipal()
        val auth = UsernamePasswordAuthenticationToken(principal, null, principal.authorities)
        val root = createRoot(auth)

        assertThat(root.hasAuthority("QUALQUER:COISA")).isFalse()
    }
}
