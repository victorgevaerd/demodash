package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario
import java.util.UUID

interface AlterarStatusUsuarioUseCase {
    fun desativar(
        username: String,
        callerId: UUID,
    ): Usuario

    fun reativar(username: String): Usuario
}
