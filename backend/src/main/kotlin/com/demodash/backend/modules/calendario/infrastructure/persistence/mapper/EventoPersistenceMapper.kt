package com.demodash.backend.modules.calendario.infrastructure.persistence.mapper

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.infrastructure.persistence.entity.EventoEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface EventoPersistenceMapper {
    fun toDomain(entity: EventoEntity): Evento

    fun toEntity(domain: Evento): EventoEntity
}
