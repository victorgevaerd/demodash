package com.demodash.backend.modules.calendario.application.port

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import java.time.Instant
import java.util.UUID

fun interface CriarEventoUseCase {
    fun execute(command: CriarEventoCommand): Evento

    data class CriarEventoCommand(
        val titulo: String,
        val descricao: String?,
        val tipo: TipoEvento,
        val dataInicio: Instant,
        val dataFim: Instant?,
        val diaInteiro: Boolean,
        val local: String?,
        val gestaoId: UUID?,
        val criadoPorId: UUID,
        /** IDs dos membros selecionados. O criador é incluído automaticamente no domínio. */
        val participantesIds: Set<UUID> = emptySet(),
        /** membroId do usuário autenticado — null para superusers sem vínculo com membro. */
        val criadoPorMembroId: UUID? = null,
    )
}
