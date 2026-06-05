package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.role.domain.model.Role
import java.util.UUID

interface GerenciarRolesUsuarioUseCase {
    fun listarRoles(username: String): List<Role>

    fun atualizarRoles(
        username: String,
        roleIds: Set<UUID>,
        callerSuperuser: Boolean,
        callerId: UUID,
    )
}
