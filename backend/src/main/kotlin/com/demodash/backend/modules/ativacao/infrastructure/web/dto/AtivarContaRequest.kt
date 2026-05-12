package com.demodash.backend.modules.ativacao.infrastructure.web.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class AtivarContaRequest(
    @field:NotBlank
    @field:Size(max = 64)
    val token: String,
    @field:NotBlank
    @field:Size(max = 128)
    val senha: String,
)
