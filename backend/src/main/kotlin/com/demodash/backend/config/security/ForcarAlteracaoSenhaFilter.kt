package com.demodash.backend.config.security

import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Bloqueia todas as requisições (exceto as whitelisted) quando o principal autenticado
 * tem deveAlterarSenha=true. Retorna 403 SENHA_EXPIRADA para forçar o usuário a alterar
 * a senha antes de usar qualquer outra funcionalidade do sistema.
 *
 * Rotas whitelisted (passam mesmo com deveAlterarSenha=true):
 * - PUT  /v1/auth/alterar-senha — endpoint de troca de senha
 * - POST /v1/auth/logout        — usuário pode sair sem trocar a senha
 * - GET  /v1/me                 — frontend precisa ler as flags para redirecionar
 */
class ForcarAlteracaoSenhaFilter(
    private val responder: AuthErrorResponder,
) : OncePerRequestFilter() {
    companion object {
        private val WHITELIST =
            setOf(
                HttpMethod.PUT to "/v1/auth/alterar-senha",
                HttpMethod.POST to "/v1/auth/logout",
                HttpMethod.GET to "/v1/me",
            )
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val requestKey = HttpMethod.valueOf(request.method) to request.servletPath
        if (requestKey in WHITELIST) {
            filterChain.doFilter(request, response)
            return
        }

        val authentication = SecurityContextHolder.getContext().authentication
        val principal = authentication?.principal as? UsuarioPrincipal

        if (principal?.deveAlterarSenha == true) {
            responder.respond(
                response,
                HttpStatus.FORBIDDEN,
                "SENHA_EXPIRADA",
                "É necessário alterar a senha antes de continuar.",
                "Acesse PUT /v1/auth/alterar-senha para definir uma nova senha.",
            )
            return
        }

        filterChain.doFilter(request, response)
    }
}
