package com.demodash.backend.modules.usuario.infrastructure.web.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Past
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class AtualizarUsuarioRequest(
    @field:Size(min = 3, max = 30)
    @field:Pattern(regexp = "^[a-z0-9_.-]+$")
    val username: String? = null,
    @field:Email
    val email: String? = null,
    @field:Size(min = 2, max = 120)
    val nome: String? = null,
    @field:Past
    val dataNascimento: LocalDate? = null,
)
