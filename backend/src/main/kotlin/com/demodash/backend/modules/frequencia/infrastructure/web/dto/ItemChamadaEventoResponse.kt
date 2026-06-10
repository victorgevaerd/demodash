package com.demodash.backend.modules.frequencia.infrastructure.web.dto

import java.util.UUID

data class ItemChamadaEventoResponse(
    val membroId: UUID,
    val membroNome: String,
    val presente: Boolean?,
)
