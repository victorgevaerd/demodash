package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.role.domain.model.Role
import java.util.UUID

interface ValidarAtribuicaoRoleUseCase {
    fun validar(
        roleIds: Set<UUID>,
        superuser: Boolean,
    ): List<Role>
}
