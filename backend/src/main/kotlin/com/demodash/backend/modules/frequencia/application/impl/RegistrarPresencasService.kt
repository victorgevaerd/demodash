package com.demodash.backend.modules.frequencia.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.frequencia.application.port.RegistrarPresencasUseCase
import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class RegistrarPresencasService(
    private val registroPresencaRepository: RegistroPresencaRepository,
    private val eventoRepository: EventoRepository,
    private val membroRepository: MembroRepository,
    private val clock: Clock,
) : RegistrarPresencasUseCase {
    override fun execute(command: RegistrarPresencasUseCase.RegistrarPresencasCommand) {
        eventoRepository.buscarPorId(command.eventoId)
            ?: throw ResourceNotFoundException("Evento", command.eventoId)

        val existentes =
            registroPresencaRepository
                .buscarPorEvento(command.eventoId)
                .associateBy { it.membroId }

        // Valida existência dos membros que ainda não têm registro neste evento
        val idsNovos = command.presencas.map { it.membroId }.toSet() - existentes.keys
        for (membroId in idsNovos) {
            membroRepository.findById(membroId)
                ?: throw ResourceNotFoundException("Membro", membroId)
        }

        val registros =
            command.presencas.map { item ->
                val existente = existentes[item.membroId]
                if (existente != null) {
                    existente.copy(
                        presente = item.presente,
                        updatedAt = clock.instant(),
                    )
                } else {
                    RegistroPresenca.create(
                        eventoId = command.eventoId,
                        membroId = item.membroId,
                        presente = item.presente,
                        registradoPorId = command.registradoPorId,
                        clock = clock,
                    )
                }
            }

        registroPresencaRepository.salvarTodos(registros)
    }
}
