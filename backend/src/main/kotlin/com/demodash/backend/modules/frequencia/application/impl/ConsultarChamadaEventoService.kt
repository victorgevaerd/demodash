package com.demodash.backend.modules.frequencia.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.frequencia.application.port.ConsultarChamadaEventoUseCase
import com.demodash.backend.modules.frequencia.domain.model.ItemChamadaEvento
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class ConsultarChamadaEventoService(
    private val registroPresencaRepository: RegistroPresencaRepository,
    private val eventoRepository: EventoRepository,
    private val membroRepository: MembroRepository,
) : ConsultarChamadaEventoUseCase {
    override fun execute(eventoId: UUID): List<ItemChamadaEvento> {
        // Valida que o evento existe e obtém os participantes cadastrados.
        val evento =
            eventoRepository.buscarPorId(eventoId)
                ?: throw ResourceNotFoundException("Evento", eventoId)

        val registros =
            registroPresencaRepository
                .buscarPorEvento(eventoId)
                .associateBy { it.membroId }

        // A chamada é escopada aos participantes do evento — não mais a todos os membros.
        return membroRepository
            .findAllByIds(evento.participantesIds)
            .map { membro -> ItemChamadaEvento.de(membro, registros[membro.id]) }
            .sortedBy { it.membroNome }
    }
}
