package com.demodash.backend.modules.auth.infrastructure.web.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class AlterarSenhaRequest(
    @field:NotBlank(message = "A senha atual é obrigatória.")
    val senhaAtual: String,
    @field:NotBlank(message = "A nova senha é obrigatória.")
    @field:Size(min = 12, message = "A nova senha deve ter no mínimo 12 caracteres.")
    @field:Pattern(
        regexp = "^(?=.*[a-zA-Z])(?=.*\\d).+$",
        message = "A nova senha deve conter pelo menos uma letra e um dígito.",
    )
    val senhaNova: String,
)
