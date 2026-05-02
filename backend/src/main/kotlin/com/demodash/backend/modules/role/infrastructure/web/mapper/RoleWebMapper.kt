package com.demodash.backend.modules.role.infrastructure.web.mapper

import com.demodash.backend.modules.role.application.port.CriarRoleUseCase
import com.demodash.backend.modules.role.application.port.EditarRoleUseCase
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.infrastructure.web.dto.CriarRoleRequest
import com.demodash.backend.modules.role.infrastructure.web.dto.EditarRoleRequest
import com.demodash.backend.modules.role.infrastructure.web.dto.RoleResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring", uses = [PermissionWebMapper::class])
interface RoleWebMapper {
    @Mapping(target = "permissionIds", source = "permissionIds")
    fun toCommand(request: CriarRoleRequest): CriarRoleUseCase.CriarRoleCommand

    @Mapping(target = "permissionIds", source = "permissionIds")
    fun toCommand(request: EditarRoleRequest): EditarRoleUseCase.EditarRoleCommand

    fun toResponse(domain: Role): RoleResponse
}
