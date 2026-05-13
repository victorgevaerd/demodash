package com.demodash.backend.modules.reset_senha.infrastructure.web.dto

import jakarta.validation.constraints.NotBlank

data class ConsumirResetSenhaRequest(
    @field:NotBlank val token: String,
    @field:NotBlank val senhaNova: String,
)
