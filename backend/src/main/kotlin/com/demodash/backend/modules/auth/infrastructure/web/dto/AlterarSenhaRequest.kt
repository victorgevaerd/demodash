package com.demodash.backend.modules.auth.infrastructure.web.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class AlterarSenhaRequest(
    @field:NotBlank(message = "A senha atual é obrigatória.")
    @field:Size(max = 128)
    val senhaAtual: String,
    @field:NotBlank(message = "A nova senha é obrigatória.")
    @field:Size(max = 128)
    val senhaNova: String,
)
