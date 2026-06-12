package com.demodash.backend.modules.calendario.domain.model

import com.demodash.backend.common.exception.domain.ValidacaoException
import java.time.Clock
import java.time.Instant
import java.util.UUID

data class Evento(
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
    val participantesIds: Set<UUID>,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    init {
        validarDatas(dataInicio, dataFim)
    }

    companion object {
        fun create(
            titulo: String,
            descricao: String?,
            tipo: TipoEvento,
            dataInicio: Instant,
            dataFim: Instant?,
            diaInteiro: Boolean,
            local: String?,
            gestaoId: UUID?,
            criadoPorId: UUID,
            participantesIds: Set<UUID>,
            criadoPorMembroId: UUID?,
            clock: Clock,
        ): Evento {
            val now = clock.instant()
            // O criador é sempre participante — garante a invariante no domínio.
            val participantesFinal = participantesIds + setOfNotNull(criadoPorMembroId)
            return Evento(
                id = UUID.randomUUID(),
                titulo = titulo,
                descricao = descricao,
                tipo = tipo,
                dataInicio = dataInicio,
                dataFim = dataFim,
                diaInteiro = diaInteiro,
                local = local,
                gestaoId = gestaoId,
                criadoPorId = criadoPorId,
                participantesIds = participantesFinal,
                createdAt = now,
                updatedAt = now,
            )
        }

        private fun validarDatas(
            dataInicio: Instant,
            dataFim: Instant?,
        ) {
            if (dataFim != null && dataFim.isBefore(dataInicio)) {
                throw ValidacaoException(
                    message = "A data de término do evento não pode ser anterior à data de início.",
                    userAction = "Informe uma data de término igual ou posterior à data de início.",
                    details = mapOf("dataFim" to "Deve ser igual ou posterior à data de início."),
                )
            }
        }
    }
}
