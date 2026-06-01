package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.model.StatusMembro
import com.demodash.backend.modules.usuario.domain.model.Usuario
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ListarUsuariosUseCase {
    fun execute(
        pageable: Pageable,
        incluirInativos: Boolean,
    ): Page<ListarUsuariosResult>

    data class ListarUsuariosResult(
        val usuario: Usuario,
        val membro: Membro?,
        val statusMembro: StatusMembro?,
    )
}
