package com.demodash.backend.modules.status.infrastructure.web.mapper

import com.demodash.backend.modules.status.domain.model.SystemStatus
import com.demodash.backend.modules.status.infrastructure.web.dto.SystemStatusResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
fun interface SystemStatusWebMapper {
    fun toResponse(domain: SystemStatus): SystemStatusResponse
}
