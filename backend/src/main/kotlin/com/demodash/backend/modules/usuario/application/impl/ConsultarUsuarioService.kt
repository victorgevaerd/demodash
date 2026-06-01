package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ConsultarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val membroRepository: MembroRepository,
) : ConsultarUsuarioUseCase {
    override fun execute(username: String): ConsultarUsuarioUseCase.ConsultarUsuarioResult {
        val usuario = usuarioRepository.findOneByUsername(username)
        val membro = usuario.membroId?.let { membroRepository.findById(it) }
        val statusMembro = membro?.calcularStatus()
        return ConsultarUsuarioUseCase.ConsultarUsuarioResult(usuario, membro, statusMembro)
    }
}
