package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.application.port.ExcluirEventoUseCase
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ExcluirEventoService(
    private val eventoRepository: EventoRepository,
) : ExcluirEventoUseCase {
    override fun execute(id: UUID) {
        eventoRepository.buscarPorId(id)
            ?: throw ResourceNotFoundException("Evento", id)
        eventoRepository.deletar(id)
    }
}
