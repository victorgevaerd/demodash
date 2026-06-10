package com.demodash.backend.modules.frequencia.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.frequencia.application.port.RegistrarPresencasUseCase
import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class RegistrarPresencasService(
    private val registroPresencaRepository: RegistroPresencaRepository,
    private val eventoRepository: EventoRepository,
    private val clock: Clock,
) : RegistrarPresencasUseCase {
    override fun execute(command: RegistrarPresencasUseCase.RegistrarPresencasCommand) {
        // Valida que o evento existe
        eventoRepository.buscarPorId(command.eventoId)
            ?: throw ResourceNotFoundException("Evento", command.eventoId)

        // Carrega registros existentes para upsert eficiente
        val existentes =
            registroPresencaRepository
                .buscarPorEvento(command.eventoId)
                .associateBy { it.membroId }

        val registros =
            command.presencas.map { item ->
                val existente = existentes[item.membroId]
                if (existente != null) {
                    // Atualiza presença e timestamp
                    existente.copy(
                        presente = item.presente,
                        updatedAt = clock.instant(),
                    )
                } else {
                    // Novo registro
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
