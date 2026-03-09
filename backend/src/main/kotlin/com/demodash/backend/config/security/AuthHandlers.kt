package com.demodash.backend.config.security

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

@Component
class JsonAuthenticationEntryPoint(
    private val responder: AuthErrorResponder,
) : AuthenticationEntryPoint {
    /**
     * Chamado quando um usuário anônimo tenta acessar um recurso protegido.
     * Retorna 401 Unauthorized.
     */
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        responder.respond(
            response,
            HttpStatus.UNAUTHORIZED,
            "Não Autenticado",
            "Acesso negado. Por favor, realize o login para acessar este recurso.",
        )
    }
}

@Component
class JsonAccessDeniedHandler(
    private val responder: AuthErrorResponder,
) : AccessDeniedHandler {
    /**
     * Chamado quando um usuário autenticado tenta acessar um recurso
     * para o qual ele não tem permissão (ex: USER tentando acessar /api/admin).
     * Retorna 403 Forbidden.
     */
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException,
    ) {
        val auth = SecurityContextHolder.getContext().authentication
        val isAuthenticated = auth != null && auth.isAuthenticated && auth.principal != "anonymousUser"

        if (!isAuthenticated) {
            // Se não está autenticado e caiu aqui, é falha de segurança inicial (ex: CSRF em endpoint público)
            responder.respond(
                response,
                HttpStatus.UNAUTHORIZED,
                "Sessão Inválida",
                "Falha na verificação de segurança ou sessão expirada. Faça o login e tente novamente.",
            )
        } else {
            // Está autenticado mas não tem a Role necessária
            responder.respond(
                response,
                HttpStatus.FORBIDDEN,
                "Acesso Proibido",
                "Você não tem permissões suficientes para esta operação.",
            )
        }
    }
}
