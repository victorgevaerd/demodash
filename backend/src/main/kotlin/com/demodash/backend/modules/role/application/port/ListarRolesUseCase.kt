package com.demodash.backend.modules.role.application.port

import com.demodash.backend.modules.role.domain.model.Role
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ListarRolesUseCase {
    fun execute(
        superuser: Boolean,
        pageable: Pageable,
    ): Page<Role>
}
