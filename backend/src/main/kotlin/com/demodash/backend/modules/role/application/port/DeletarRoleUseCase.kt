package com.demodash.backend.modules.role.application.port

import java.util.UUID

interface DeletarRoleUseCase {
    fun execute(
        id: UUID,
        callerSuperuser: Boolean,
    )
}
