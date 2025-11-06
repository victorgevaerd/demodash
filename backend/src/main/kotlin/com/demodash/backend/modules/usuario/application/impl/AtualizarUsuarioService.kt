package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import org.springframework.stereotype.Service
import java.time.Clock

@Service
class AtualizarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : AtualizarUsuarioUseCase {
    override fun execute(
        username: String,
        command: AtualizarUsuarioUseCase.AtualizarUsuarioCommand,
    ): Usuario {
        val usuarioExistente = usuarioRepository.findOneByUsername(username)

        if (command.username != null && !command.username.equals(usuarioExistente.username, ignoreCase = true)) {
            val outroUsuarioComUsername = usuarioRepository.findByUsername(command.username)
            if (outroUsuarioComUsername != null && outroUsuarioComUsername.id != usuarioExistente.id) {
                throw ConflictException(
                    message = "Username '${command.username}' já está em uso.",
                    userAction = "O nome de usuário informado já está cadastrado. Por favor, escolha outro.",
                )
            }
        }

        if (command.email != null && !command.email.equals(usuarioExistente.email, ignoreCase = true)) {
            val outroUsuarioComEmail = usuarioRepository.findByEmail(command.email)
            if (outroUsuarioComEmail != null && outroUsuarioComEmail.id != usuarioExistente.id) {
                throw ConflictException(
                    message = "Email '${command.email}' já está em uso.",
                    userAction = "O e-mail informado já está cadastrado. Por favor, utilize outro.",
                )
            }
        }

        val newPasswordHash =
            if (command.password != null) {
                passwordEncoderPort.encode(command.password)
            } else {
                usuarioExistente.passwordHash
            }

        val usuarioAtualizado =
            usuarioExistente.copy(
                username = command.username ?: usuarioExistente.username,
                email = command.email ?: usuarioExistente.email,
                passwordHash = newPasswordHash,
                updatedAt = clock.instant(),
            )

        return usuarioRepository.update(usuarioAtualizado)
    }
}
