package com.demodash.backend.modules.role.application.port

import com.demodash.backend.modules.role.domain.model.Role
import java.util.UUID

interface BuscarRoleUseCase {
    fun execute(
        id: UUID,
        superuser: Boolean,
    ): Role
}
