package com.demodash.backend.modules.role.application.port

import com.demodash.backend.modules.role.domain.model.Role
import java.util.UUID

interface EditarRoleUseCase {
    fun execute(
        id: UUID,
        command: EditarRoleCommand,
        superuser: Boolean,
    ): Role

    data class EditarRoleCommand(
        val nome: String,
        val descricao: String?,
        val permissionIds: Set<UUID>,
        val padrao: Boolean = false,
    )
}
