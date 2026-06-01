package com.demodash.backend.modules.auth.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.BusinessRuleException
import com.demodash.backend.common.exception.domain.validarSenhaForte
import com.demodash.backend.modules.auth.application.port.AlterarSenhaUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class AlterarSenhaService(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : AlterarSenhaUseCase {
    override fun execute(command: AlterarSenhaUseCase.AlterarSenhaCommand) {
        validarSenhaForte(command.senhaNova)

        val usuario = usuarioRepository.findOneByEmail(command.email)

        if (!passwordEncoderPort.matches(command.senhaAtual, usuario.passwordHash)) {
            throw BusinessRuleException(
                message = "Senha atual informada está incorreta.",
                userAction = "Verifique a senha atual e tente novamente.",
            )
        }

        // String equality cobre o no-op literal. A checagem via encoder (matches(senhaNova, hash)) foi
        // removida porque colisão Argon2id é criptograficamente inviável na prática. Se o algoritmo
        // de hash mudar para algo com risco de colisão real, restaurar o check de encoder aqui.
        if (command.senhaNova == command.senhaAtual) {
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
