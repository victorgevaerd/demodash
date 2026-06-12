package com.demodash.backend.modules.frequencia.infrastructure.persistence.mapper

import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.infrastructure.persistence.entity.RegistroPresencaEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface RegistroPresencaPersistenceMapper {
    fun toDomain(entity: RegistroPresencaEntity): RegistroPresenca

    fun toEntity(domain: RegistroPresenca): RegistroPresencaEntity
}
