package com.demodash.backend.modules.ativacao.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.validarSenhaForte
import com.demodash.backend.modules.ativacao.application.port.AtivarContaUseCase
import com.demodash.backend.modules.ativacao.domain.exception.TokenInvalidoException
import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import com.demodash.backend.modules.ativacao.domain.port.TokenAtivacaoRepository
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class AtivarContaService(
    private val tokenAtivacaoRepository: TokenAtivacaoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : AtivarContaUseCase {
    override fun execute(command: AtivarContaUseCase.AtivarContaCommand) {
        validarSenhaForte(command.senha)

        val tokenHash = TokenAtivacao.sha256hex(command.token)
        val token = tokenAtivacaoRepository.findByTokenHash(tokenHash) ?: throw TokenInvalidoException()

        val now = clock.instant()
        if (token.usadoEm != null || token.invalidadoEm != null || token.expiraEm.isBefore(now)) {
            throw TokenInvalidoException()
        }

        val usuario = usuarioRepository.findOneById(token.usuarioId)
        // Token de ativação só pode ser consumido por contas pendentes (nunca completaram o setup).
        // Completar a ativação não levanta um bloqueio imposto por admin — banido+pendente permanece bloqueado.
        if (!usuario.pendenteAtivacao) throw TokenInvalidoException()

        usuarioRepository.update(
            usuario.copy(
                passwordHash = passwordEncoderPort.encode(command.senha),
                pendenteAtivacao = false,
                deveAlterarSenha = false,
                updatedAt = now,
            ),
        )

        tokenAtivacaoRepository.update(token.copy(usadoEm = now, updatedAt = now))
        tokenAtivacaoRepository.invalidarTokensAtivos(token.usuarioId)
    }
}
