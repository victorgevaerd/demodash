package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.model.StatusMembro
import com.demodash.backend.modules.usuario.domain.model.Usuario

interface AtualizarUsuarioUseCase {
    fun execute(
        username: String,
        command: AtualizarUsuarioCommand,
    ): Result

    data class AtualizarUsuarioCommand(
        val username: String?,
        val email: String?,
    )

    data class Result(
        val usuario: Usuario,
        val membro: Membro?,
        val statusMembro: StatusMembro?,
    )
}
