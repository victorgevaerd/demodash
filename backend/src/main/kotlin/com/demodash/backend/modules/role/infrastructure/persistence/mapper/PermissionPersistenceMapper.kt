package com.demodash.backend.modules.role.infrastructure.persistence.mapper

import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface PermissionPersistenceMapper {
    fun toDomain(entity: PermissionEntity): Permission

    fun toEntity(domain: Permission): PermissionEntity
}
