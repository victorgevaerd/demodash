package com.demodash.backend.modules.role.infrastructure.web.mapper

import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.infrastructure.web.dto.PermissionResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface PermissionWebMapper {
    fun toResponse(domain: Permission): PermissionResponse
}
