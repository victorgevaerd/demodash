package com.demodash.backend.modules.calendario.infrastructure.web.mapper

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.infrastructure.web.dto.EventoResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface EventoWebMapper {
    fun toResponse(evento: Evento): EventoResponse
}
