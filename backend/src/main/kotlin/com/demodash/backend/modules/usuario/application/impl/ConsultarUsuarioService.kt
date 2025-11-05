package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import org.springframework.stereotype.Service

@Service
class ConsultarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
) : ConsultarUsuarioUseCase {
    override fun execute(username: String): Usuario {
        val usuario =
            usuarioRepository.findByUsername(username) ?: throw ResourceNotFoundException(
                resourceName = "Usuário",
                resourceId = username,
            )

        return usuario
    }
}
