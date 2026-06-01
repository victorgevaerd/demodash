package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

interface CriarUsuarioAdminUseCase {
    fun execute(command: CriarAdminCommand): Usuario

    data class CriarAdminCommand(
        val username: String,
        val email: String,
        val password: String,
    )
}
