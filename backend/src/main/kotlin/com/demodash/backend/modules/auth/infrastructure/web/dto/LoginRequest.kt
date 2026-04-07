package com.demodash.backend.modules.auth.infrastructure.web.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "Email não pode ser vazio")
    @field:Email(message = "Formato de email inválido")
    val email: String,
    @field:NotBlank(message = "Senha não pode ser vazia")
    val password: String,
)
