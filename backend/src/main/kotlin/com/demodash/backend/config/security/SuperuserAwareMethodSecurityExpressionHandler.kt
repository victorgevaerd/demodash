package com.demodash.backend.config.security

import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import org.aopalliance.intercept.MethodInvocation
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.expression.EvaluationContext
import org.springframework.expression.spel.support.StandardEvaluationContext
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations
import org.springframework.security.core.Authentication
import java.util.function.Supplier

// Classe de configuração separada do SecurityConfig para evitar dependência circular
// de inicialização — PrePostMethodSecurityConfiguration é processado antes do SecurityConfig.
@Configuration
class MethodSecurityExpressionHandlerConfig {
    @Bean
    fun methodSecurityExpressionHandler(): MethodSecurityExpressionHandler =
        SuperuserAwareMethodSecurityExpressionHandler()
}

class SuperuserAwareMethodSecurityExpressionHandler : DefaultMethodSecurityExpressionHandler() {
    // Spring Security 6.5.x chama createEvaluationContext(Supplier<Authentication>, MethodInvocation)
    // via um método privado interno — a assinatura protegida createSecurityExpressionRoot(Authentication)
    // deixou de ser o ponto de entrada principal e nunca é invocada diretamente pelo PreAuthorizeAuthorizationManager.
    // Por isso sobrescrevemos createEvaluationContext para interceptar o fluxo correto.
    override fun createEvaluationContext(
        authentication: Supplier<Authentication>,
        invocation: MethodInvocation,
    ): EvaluationContext {
        val context = super.createEvaluationContext(authentication, invocation)
        val principal = authentication.get().principal
        if (principal is UsuarioPrincipal && principal.superuser) {
            val originalRoot = context.rootObject.value as MethodSecurityExpressionOperations
            (context as StandardEvaluationContext).setRootObject(SuperuserBypassExpressionRoot(originalRoot))
        }
        return context
    }
}

/**
 * Bypass do superuser cobre **apenas** as 4 operações boolean clássicas de SpEL:
 * `hasAuthority`, `hasAnyAuthority`, `hasRole`, `hasAnyRole`.
 *
 * NÃO cobre:
 * - `hasPermission(...)` (Spring `PermissionEvaluator`) — chamadas continuam no delegate.
 * - SpEL custom como `@bean.check(...)`, `principal.foo == ...` — também no delegate.
 *
 * Se for necessário gating com `hasPermission`, registre um `PermissionEvaluator`
 * que avalia `superuser` antes do check do recurso, ou expanda este bypass.
 */
private class SuperuserBypassExpressionRoot(
    private val delegate: MethodSecurityExpressionOperations,
) : MethodSecurityExpressionOperations by delegate {
    override fun hasAuthority(authority: String): Boolean = true

    override fun hasAnyAuthority(vararg authorities: String): Boolean = true

    override fun hasRole(role: String): Boolean = true

    override fun hasAnyRole(vararg roles: String): Boolean = true
}
