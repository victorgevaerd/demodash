package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.model.StatusMembro
import com.demodash.backend.modules.usuario.domain.model.Usuario

interface ConsultarUsuarioUseCase {
    fun execute(username: String): ConsultarUsuarioResult

    data class ConsultarUsuarioResult(
        val usuario: Usuario,
        val membro: Membro?,
        val statusMembro: StatusMembro?,
    )
}
