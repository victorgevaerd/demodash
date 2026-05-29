package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.application.port.ListarUsuariosUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarUsuariosService(
    private val usuarioRepository: UsuarioRepository,
    private val membroRepository: MembroRepository,
) : ListarUsuariosUseCase {
    override fun execute(
        pageable: Pageable,
        incluirInativos: Boolean,
    ): Page<ListarUsuariosUseCase.ListarUsuariosResult> =
        usuarioRepository.findAll(pageable, incluirInativos).map { usuario ->
            val membro = usuario.membroId?.let { membroRepository.findById(it) }
            val statusMembro = membro?.calcularStatus()
            ListarUsuariosUseCase.ListarUsuariosResult(usuario, membro, statusMembro)
        }
}
