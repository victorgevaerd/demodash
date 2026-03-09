package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioAutenticadoUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import org.springframework.stereotype.Service

@Service
class ConsultarUsuarioAutenticadoService(
    private val usuarioRepository: UsuarioRepository,
) : ConsultarUsuarioAutenticadoUseCase {
    override fun execute(email: String): Usuario {
        val usuario = usuarioRepository.findOneByEmail(email)
        return usuario
    }
}
