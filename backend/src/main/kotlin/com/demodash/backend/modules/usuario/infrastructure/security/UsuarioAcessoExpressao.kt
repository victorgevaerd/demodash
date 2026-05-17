package com.demodash.backend.modules.usuario.infrastructure.security

import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Component
import java.util.UUID

@Component("usuarioAcessoExpressao")
class UsuarioAcessoExpressao(
    private val usuarioRepository: UsuarioRepository,
) {
    fun isSelf(
        username: String,
        principal: Any?,
    ): Boolean {
        if (principal !is UsuarioPrincipal) return false
        val usuario = usuarioRepository.findByUsername(username) ?: return false
        return usuario.id == principal.usuarioId
    }

    fun isSelfById(
        id: UUID,
        principal: Any?,
    ): Boolean {
        if (principal !is UsuarioPrincipal) return false
        return id == principal.usuarioId
    }
}
