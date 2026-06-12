package com.demodash.backend.modules.frequencia.domain.model

import java.time.Instant
import java.util.UUID

/** Item do histórico de frequência de um membro: referência ao evento e status de presença. */
data class ItemHistoricoFrequencia(
    val eventoId: UUID,
    val eventoTitulo: String,
    val eventoDataInicio: Instant,
    val presente: Boolean,
)

/** Histórico completo de frequência de um membro com resumo agregado. */
data class HistoricoFrequenciaMembro(
    val membroId: UUID,
    val membroNome: String,
    val totalRegistros: Long,
    val totalPresencas: Long,
    val percentual: Double,
    val historico: List<ItemHistoricoFrequencia>,
)
