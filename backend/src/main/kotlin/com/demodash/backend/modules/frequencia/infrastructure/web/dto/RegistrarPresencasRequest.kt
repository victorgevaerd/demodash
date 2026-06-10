package com.demodash.backend.modules.frequencia.infrastructure.web.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import java.util.UUID

data class RegistrarPresencasRequest(
    @field:NotEmpty(message = "A lista de presenças não pode ser vazia.")
    @field:Valid
    val presencas: List<ItemPresencaRequest>,
)

data class ItemPresencaRequest(
    val membroId: UUID,
    val presente: Boolean,
)
