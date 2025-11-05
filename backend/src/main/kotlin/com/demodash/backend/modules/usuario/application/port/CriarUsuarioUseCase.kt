package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

fun interface CriarUsuarioUseCase {
    fun execute(command: CriarUsuarioCommand): Usuario

    data class CriarUsuarioCommand(
        val username: String,
        val email: String,
        val password: String,
    )
}
