package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.infrastructure.web.dto.ApiMessageResponse
import com.demodash.backend.modules.auth.infrastructure.web.dto.LoginRequest
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
) {
    // HttpSessionSecurityContextRepository persiste o contexto de segurança na sessão HTTP,
    // que o Spring Session JDBC intercepta e armazena no banco de dados.
    private val securityContextRepository = HttpSessionSecurityContextRepository()

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody loginRequest: LoginRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ApiMessageResponse {
        val authToken = UsernamePasswordAuthenticationToken(loginRequest.username, loginRequest.password)
        val authentication = authenticationManager.authenticate(authToken)

        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        SecurityContextHolder.setContext(context)
        securityContextRepository.saveContext(context, request, response)

        return ApiMessageResponse(message = "Login bem-sucedido")
    }
}
