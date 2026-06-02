package com.demodash.backend.modules.role.application.port

import java.util.UUID

interface SessionInvalidacaoUseCase {
    fun invalidarSessoesDosUsuarios(emails: Collection<String>)

    fun invalidarSessoesDosUsuariosComRole(roleId: UUID)
}
