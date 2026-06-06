package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.modules.calendario.application.port.ListarEventosUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import org.springframework.data.domain.Page
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarEventosService(
    private val eventoRepository: EventoRepository,
) : ListarEventosUseCase {
    override fun execute(command: ListarEventosUseCase.ListarEventosCommand): Page<Evento> =
        eventoRepository.listar(command.filtros, command.pageable)
}
