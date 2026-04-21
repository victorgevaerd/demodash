package com.demodash.backend.modules.auth.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.BusinessRuleException
import com.demodash.backend.modules.auth.application.port.AlterarSenhaUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import java.time.Clock

@Service
class AlterarSenhaService(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : AlterarSenhaUseCase {
    override fun execute(command: AlterarSenhaUseCase.AlterarSenhaCommand) {
        val usuario = usuarioRepository.findOneByEmail(command.email)

        if (!passwordEncoderPort.matches(command.senhaAtual, usuario.passwordHash)) {
            throw BusinessRuleException(
                message = "Senha atual informada está incorreta.",
                userAction = "Verifique a senha atual e tente novamente.",
            )
        }

        // Rejeita no-op antes de qualquer hash (string equality)
        if (command.senhaNova == command.senhaAtual) {
            throw BusinessRuleException(
                message = "A nova senha deve ser diferente da senha atual.",
                userAction = "Escolha uma senha diferente da atual.",
            )
        }

        // Defesa em profundidade: rejeita mesmo se a nova senha produzir o mesmo hash
        if (passwordEncoderPort.matches(command.senhaNova, usuario.passwordHash)) {
            throw BusinessRuleException(
                message = "A nova senha deve ser diferente da senha atual.",
                userAction = "Escolha uma senha diferente da atual.",
            )
        }

        val novoHash = passwordEncoderPort.encode(command.senhaNova)
        val usuarioAtualizado =
            usuario.copy(
                passwordHash = novoHash,
                deveAlterarSenha = false,
                updatedAt = clock.instant(),
            )
        usuarioRepository.update(usuarioAtualizado)
    }
}
