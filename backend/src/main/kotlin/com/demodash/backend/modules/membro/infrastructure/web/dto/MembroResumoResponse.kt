package com.demodash.backend.modules.membro.infrastructure.web.dto

import java.util.UUID

data class MembroResumoResponse(
    val id: UUID,
    val nome: String,
)
