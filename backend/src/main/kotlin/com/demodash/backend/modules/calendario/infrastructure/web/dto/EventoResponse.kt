package com.demodash.backend.modules.calendario.infrastructure.web.dto

import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import java.time.Instant
import java.util.UUID

data class EventoResponse(
    val id: UUID,
    val titulo: String,
    val descricao: String?,
    val tipo: TipoEvento,
    val dataInicio: Instant,
    val dataFim: Instant?,
    val diaInteiro: Boolean,
    val local: String?,
    val gestaoId: UUID?,
    val criadoPorId: UUID,
    val participantesIds: List<UUID>,
    val createdAt: Instant,
    val updatedAt: Instant,
)
