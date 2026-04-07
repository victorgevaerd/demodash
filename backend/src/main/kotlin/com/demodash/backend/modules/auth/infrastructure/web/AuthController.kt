package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.infrastructure.web.dto.ApiMessageResponse
import com.demodash.backend.modules.auth.infrastructure.web.dto.LoginRequest
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    // Persiste o SecurityContext na HttpSession — o Spring Session JDBC intercepta e grava em TB_SESSIONS.
    private val securityContextRepository: SecurityContextRepository,
) {
    @PostMapping("/login")
    fun login(
        @Valid @RequestBody loginRequest: LoginRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ApiMessageResponse {
        // O primeiro argumento do UsernamePasswordAuthenticationToken é semanticamente o
        // "principal identifier" — no domínio deste projeto é o email do usuário, que o
        // UserDetailsServiceImpl.loadUserByUsername usa como chave para findByEmail.
        val authToken = UsernamePasswordAuthenticationToken(loginRequest.email, loginRequest.password)
        val authentication = authenticationManager.authenticate(authToken)

        // Proteção contra session fixation: invalida qualquer sessão anônima pré-existente
        // antes de associar o SecurityContext autenticado a uma nova HttpSession. Isso garante
        // que um atacante que tenha obtido o SESSION de uma vítima anônima (via XSS, MITM em
        // conexão downgradeada, link compartilhado, etc.) não consiga reutilizá-lo após o login.
        request.getSession(false)?.invalidate()
        request.getSession(true)

        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        SecurityContextHolder.setContext(context)
        securityContextRepository.saveContext(context, request, response)

        return ApiMessageResponse(message = "Login bem-sucedido")
    }
}
