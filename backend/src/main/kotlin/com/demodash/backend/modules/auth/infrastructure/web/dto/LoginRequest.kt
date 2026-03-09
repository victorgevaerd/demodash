package com.demodash.backend.modules.auth.infrastructure.web.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "Username (email) não pode ser vazio")
    @field:Email(message = "Formato de email inválido")
    val username: String,

    @field:NotBlank(message = "Password não pode ser vazio")
    val password: String
)
