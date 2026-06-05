package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.application.port.EditarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class EditarEventoService(
    private val eventoRepository: EventoRepository,
    private val clock: Clock,
) : EditarEventoUseCase {
    override fun execute(command: EditarEventoUseCase.EditarEventoCommand): Evento {
        val evento =
            eventoRepository.buscarPorId(command.id)
                ?: throw ResourceNotFoundException("Evento", command.id)

        val atualizado =
            evento.copy(
                titulo = command.titulo ?: evento.titulo,
                descricao = command.descricao ?: evento.descricao,
                tipo = command.tipo ?: evento.tipo,
                dataInicio = command.dataInicio ?: evento.dataInicio,
                dataFim = command.dataFim ?: evento.dataFim,
                diaInteiro = command.diaInteiro ?: evento.diaInteiro,
                local = command.local ?: evento.local,
                updatedAt = clock.instant(),
            )

        return eventoRepository.atualizar(atualizado)
    }
}
