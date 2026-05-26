package com.demodash.backend.modules.usuario.infrastructure.security

import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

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

    // Lê o principal do SecurityContextHolder para evitar conflito com SuperuserBypassExpressionRoot,
    // que substitui o root object do SpEL e não expõe `principal` como propriedade.
    fun podeAlterarUsuario(username: String): Boolean {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        if (principal !is UsuarioPrincipal) return false
        if (principal.superuser) return true
        val alvo = usuarioRepository.findByUsername(username) ?: return true
        return !alvo.superuser
    }
}
