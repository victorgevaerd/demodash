package com.demodash.backend.modules.membro.infrastructure.persistence.mapper

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.infrastructure.persistence.entity.MembroEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface MembroPersistenceMapper {
    fun toDomain(entity: MembroEntity): Membro

    fun toEntity(domain: Membro): MembroEntity
}
