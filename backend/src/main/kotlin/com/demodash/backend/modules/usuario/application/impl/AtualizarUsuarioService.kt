package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ValidacaoException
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
                    errorCode = "USERNAME_DUPLICADO",
                )
            }
        }

        val usuarioAtualizado =
            usuarioExistente.copy(
                username = command.username ?: usuarioExistente.username,
                updatedAt = clock.instant(),
            )

        val usuario = usuarioRepository.update(usuarioAtualizado)

        val temAlteracaoMembro =
            command.nome != null ||
                command.dataNascimento != null ||
                command.idDeMolay != null ||
                command.dataIniciacao != null ||
                command.dataElevacao != null

        // Superuser bootstrap não tem Membro vinculado: campos de Membro são ignorados silenciosamente.
        val membroAtualizado =
            if (temAlteracaoMembro && usuario.membroId != null) {
                val membroExistente = membroRepository.findById(usuario.membroId)
                if (membroExistente != null) {
                    if (command.idDeMolay != null && command.idDeMolay != membroExistente.idDeMolay) {
                        membroRepository.findByIdDeMolay(command.idDeMolay)
                            ?.takeIf { it.id != membroExistente.id }
                            ?.let {
                                throw ConflictException(
                                    message = "ID DeMolay '${command.idDeMolay}' já está em uso.",
                                    userAction = "O ID DeMolay informado já está cadastrado.",
                                    errorCode = "ID_DEMOLAY_DUPLICADO",
                                )
                            }
                    }

                    val novaIniciacao = command.dataIniciacao ?: membroExistente.dataIniciacao
                    val novaElevacao = command.dataElevacao ?: membroExistente.dataElevacao
                    if (novaElevacao != null && novaElevacao.isBefore(novaIniciacao)) {
                        throw ValidacaoException(
                            message = "Data de elevação não pode ser anterior à data de iniciação.",
                            userAction = "Verifique as datas informadas.",
                            details = mapOf("dataElevacao" to "A data de elevação não pode ser anterior à data de iniciação."),
                        )
                    }

                    membroRepository.save(
                        membroExistente.copy(
                            nome = command.nome ?: membroExistente.nome,
                            dataNascimento = command.dataNascimento ?: membroExistente.dataNascimento,
                            idDeMolay = command.idDeMolay ?: membroExistente.idDeMolay,
                            dataIniciacao = command.dataIniciacao ?: membroExistente.dataIniciacao,
                            dataElevacao = if (command.dataElevacao != null) command.dataElevacao else membroExistente.dataElevacao,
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
