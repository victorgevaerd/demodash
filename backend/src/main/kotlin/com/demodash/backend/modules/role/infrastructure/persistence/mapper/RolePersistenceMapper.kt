package com.demodash.backend.modules.role.infrastructure.persistence.mapper

import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import com.demodash.backend.modules.role.infrastructure.persistence.entity.RoleEntity
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring", uses = [PermissionPersistenceMapper::class])
interface RolePersistenceMapper {
    fun toDomain(entity: RoleEntity): Role

    @Mapping(target = "permissions", ignore = true)
    fun toEntityWithoutPermissions(domain: Role): RoleEntity

    fun toEntity(
        domain: Role,
        permissions: MutableSet<PermissionEntity>,
    ): RoleEntity =
        RoleEntity(
            id = domain.id,
            nome = domain.nome,
            descricao = domain.descricao,
            sistema = domain.sistema,
            padrao = domain.padrao,
            permissions = permissions,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
        )
}
