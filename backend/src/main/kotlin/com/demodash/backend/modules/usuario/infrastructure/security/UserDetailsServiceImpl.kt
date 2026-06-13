package com.demodash.backend.modules.usuario.infrastructure.security

import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UserDetailsServiceImpl(
    private val userRepository: UsuarioRepository,
) : UserDetailsService {
    override fun loadUserByUsername(username: String): UsuarioPrincipal {
        val user =
            userRepository.findByEmail(username)
                ?: throw UsernameNotFoundException("Usuário não encontrado com o identificador: $username")

        val authorities =
            userRepository
                .findPermissoesByEmail(username)
                .map { SimpleGrantedAuthority(it) }

        return UsuarioPrincipal(
            usuarioId = user.id,
            usuarioUsername = user.username,
            usuarioEmail = user.email,
            membroId = user.membroId,
            superuser = user.superuser,
            bloqueado = user.bloqueado,
            pendenteAtivacao = user.pendenteAtivacao,
            deveAlterarSenha = user.deveAlterarSenha,
            passwordHash = user.passwordHash,
            grantedAuthorities = authorities,
        )
    }
}
