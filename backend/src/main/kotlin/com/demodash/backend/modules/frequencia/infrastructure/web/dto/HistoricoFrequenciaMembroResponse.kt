package com.demodash.backend.modules.frequencia.infrastructure.web.dto

import java.time.Instant
import java.util.UUID

data class ItemHistoricoFrequenciaResponse(
    val eventoId: UUID,
    val eventoTitulo: String,
    val eventoDataInicio: Instant,
    val presente: Boolean,
)

data class HistoricoFrequenciaMembroResponse(
    val membroId: UUID,
    val membroNome: String,
    val totalRegistros: Long,
    val totalPresencas: Long,
    val percentual: Double,
    val historico: List<ItemHistoricoFrequenciaResponse>,
)
