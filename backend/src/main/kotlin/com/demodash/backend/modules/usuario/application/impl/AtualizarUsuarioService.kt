package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class AtualizarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val membroRepository: MembroRepository,
    private val clock: Clock,
) : AtualizarUsuarioUseCase {
    override fun execute(
        username: String,
        command: AtualizarUsuarioUseCase.AtualizarUsuarioCommand,
    ): AtualizarUsuarioUseCase.Result {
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

        val usuarioAtualizado =
            usuarioExistente.copy(
                username = command.username ?: usuarioExistente.username,
                email = command.email ?: usuarioExistente.email,
                updatedAt = clock.instant(),
            )

        val usuario = usuarioRepository.update(usuarioAtualizado)

        // Superuser bootstrap não tem Membro vinculado: nome/dataNascimento são ignorados silenciosamente.
        val membroAtualizado =
            if ((command.nome != null || command.dataNascimento != null) && usuario.membroId != null) {
                val membroExistente = membroRepository.findById(usuario.membroId)
                if (membroExistente != null) {
                    membroRepository.save(
                        membroExistente.copy(
                            nome = command.nome ?: membroExistente.nome,
                            dataNascimento = command.dataNascimento ?: membroExistente.dataNascimento,
                            updatedAt = clock.instant(),
                        ),
                    )
                } else {
                    null
                }
            } else {
                usuario.membroId?.let { membroRepository.findById(it) }
            }

        val statusMembro = membroAtualizado?.calcularStatus()
        return AtualizarUsuarioUseCase.Result(usuario, membroAtualizado, statusMembro)
    }
}
