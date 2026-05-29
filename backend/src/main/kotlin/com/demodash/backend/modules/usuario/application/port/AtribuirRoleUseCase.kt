package com.demodash.backend.modules.usuario.application.port

import java.util.UUID

interface AtribuirRoleUseCase {
    fun atribuirRoles(
        usuarioId: UUID,
        roleIds: Set<UUID>,
    ): Boolean

    fun definirUsuariosDoRole(
        roleId: UUID,
        usuarioIds: Set<UUID>,
    ): Set<UUID>
}
