package com.demodash.backend.modules.ativacao.infrastructure.web.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class AtivarContaRequest(
    @field:NotBlank
    val token: String,
    @field:NotBlank
    @field:Size(min = 12)
    val senha: String,
)
