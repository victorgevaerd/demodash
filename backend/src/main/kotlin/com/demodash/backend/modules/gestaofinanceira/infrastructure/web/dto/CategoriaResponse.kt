package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import java.time.Instant
import java.util.UUID

data class CategoriaResponse(
    val id: UUID,
    val nome: String,
    val tipo: TipoTransacao,
    val descricao: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)
