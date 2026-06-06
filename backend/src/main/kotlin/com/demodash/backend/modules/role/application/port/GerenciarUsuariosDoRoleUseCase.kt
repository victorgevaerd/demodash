package com.demodash.backend.modules.role.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario
import java.util.UUID

interface GerenciarUsuariosDoRoleUseCase {
    fun listarUsuarios(roleId: UUID): List<Usuario>

    fun atualizarUsuarios(
        roleId: UUID,
        usuarioIds: Set<UUID>,
        callerSuperuser: Boolean,
        callerId: UUID,
    )
}
