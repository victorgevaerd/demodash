package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.application.port.ConsultarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class ConsultarEventoService(
    private val eventoRepository: EventoRepository,
) : ConsultarEventoUseCase {
    override fun execute(id: UUID): Evento =
        eventoRepository.buscarPorId(id)
            ?: throw ResourceNotFoundException("Evento", id)
}
