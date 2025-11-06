package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import org.springframework.stereotype.Service
import java.time.Clock

@Service
class CriarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val clock: Clock,
) : CriarUsuarioUseCase {
    override fun execute(command: CriarUsuarioUseCase.CriarUsuarioCommand): Usuario {
        if (usuarioRepository.findByUsername(command.username) != null) {
            throw ConflictException(
                message = "Username '${command.username}' já está em uso.",
                userAction = "O nome de usuário informado já está cadastrado. Por favor, escolha outro.",
            )
        }

        if (usuarioRepository.findByEmail(command.email) != null) {
            throw ConflictException(
                message = "Email '${command.email}' já está em uso.",
                userAction = "O e-mail informado já está cadastrado. Por favor, utilize outro.",
            )
        }

        val novoUsuario =
            Usuario.create(
                username = command.username,
                email = command.email,
                passwordHash = command.password, // Senha em texto puro por enquanto
                clock = clock,
            )

        return usuarioRepository.save(novoUsuario)
    }
}
