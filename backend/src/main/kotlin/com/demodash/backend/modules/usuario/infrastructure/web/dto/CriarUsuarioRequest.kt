package com.demodash.backend.modules.usuario.infrastructure.web.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Past
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.util.UUID

data class CriarUsuarioRequest(
    @field:NotBlank
    @field:Pattern(
        regexp = "^[a-z0-9_.\\-]{3,30}$",
        message = "Deve ter 3-30 caracteres com letras minúsculas, números, _, . ou -",
    )
    val username: String,
    @field:NotBlank
    @field:Email
    val email: String,
    @field:NotBlank
    @field:Size(min = 2, max = 120)
    val nome: String,
    @field:NotBlank
    @field:Size(max = 20)
    val idDeMolay: String,
    @field:NotNull
    @field:Past
    val dataNascimento: LocalDate,
    @field:NotNull
    @field:PastOrPresent
    val dataIniciacao: LocalDate,
    @field:PastOrPresent
    val dataElevacao: LocalDate?,
    @field:NotNull
    @field:Size(min = 1)
    val roleIds: Set<UUID>,
)
