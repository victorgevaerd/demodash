package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioAutenticadoUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ConsultarUsuarioAutenticadoService(
    private val usuarioRepository: UsuarioRepository,
) : ConsultarUsuarioAutenticadoUseCase {
    override fun execute(email: String): Usuario? = usuarioRepository.findByEmail(email)
}
