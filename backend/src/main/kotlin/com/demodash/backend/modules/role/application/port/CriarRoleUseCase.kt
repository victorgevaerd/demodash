package com.demodash.backend.modules.role.application.port

import com.demodash.backend.modules.role.domain.model.Role
import java.util.UUID

interface CriarRoleUseCase {
    fun execute(
        command: CriarRoleCommand,
        superuser: Boolean,
    ): Role

    data class CriarRoleCommand(
        val nome: String,
        val descricao: String?,
        val sistema: Boolean = false,
        val padrao: Boolean = false,
        val permissionIds: Set<UUID>,
    )
}
