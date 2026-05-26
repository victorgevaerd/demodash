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
class AtivarContaService(
    private val tokenAtivacaoRepository: TokenAtivacaoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : AtivarContaUseCase {
    @Transactional
    override fun executar(command: AtivarContaUseCase.AtivarContaCommand) {
        validarSenhaForte(command.senha)

        val tokenHash = TokenAtivacao.sha256hex(command.token)
        val token = tokenAtivacaoRepository.findByTokenHash(tokenHash) ?: throw TokenInvalidoException()

        val now = clock.instant()
        if (token.usadoEm != null || token.invalidadoEm != null || token.expiraEm.isBefore(now)) {
            throw TokenInvalidoException()
        }

        val usuario = usuarioRepository.findOneById(token.usuarioId)
        if (usuario.ativo) throw TokenInvalidoException()

        usuarioRepository.update(
            usuario.copy(
                passwordHash = passwordEncoderPort.encode(command.senha),
                ativo = true,
                deveAlterarSenha = false,
                updatedAt = now,
            ),
        )

        tokenAtivacaoRepository.update(token.copy(usadoEm = now, updatedAt = now))
        tokenAtivacaoRepository.invalidarTokensAtivos(token.usuarioId)
    }
}
