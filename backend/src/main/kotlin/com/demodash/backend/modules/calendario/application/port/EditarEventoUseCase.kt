package com.demodash.backend.modules.calendario.application.port

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import java.time.Instant
import java.util.UUID

fun interface EditarEventoUseCase {
    fun execute(command: EditarEventoCommand): Evento

    data class EditarEventoCommand(
        val id: UUID,
        val titulo: String,
        val descricao: String?,
        val tipo: TipoEvento,
        val dataInicio: Instant,
        val dataFim: Instant?,
        val diaInteiro: Boolean,
        val local: String?,
        val gestaoId: UUID?,
        /** IDs dos membros participantes. O criador original é sempre reincluído no serviço. */
        val participantesIds: Set<UUID> = emptySet(),
    )
}
