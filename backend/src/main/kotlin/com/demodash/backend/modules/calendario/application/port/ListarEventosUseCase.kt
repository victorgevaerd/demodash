package com.demodash.backend.modules.calendario.application.port

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoFiltros
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

fun interface ListarEventosUseCase {
    fun execute(command: ListarEventosCommand): Page<Evento>

    data class ListarEventosCommand(
        val filtros: EventoFiltros,
        val pageable: Pageable,
    )
}
