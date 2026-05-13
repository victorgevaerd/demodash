package com.demodash.backend.modules.reset_senha.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.validarSenhaForte
import com.demodash.backend.modules.reset_senha.application.port.ConsumirResetSenhaUseCase
import com.demodash.backend.modules.reset_senha.domain.exception.TokenResetSenhaInvalidoException
import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.domain.port.TokenResetSenhaRepository
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
class ConsumirResetSenhaService(
    private val tokenResetSenhaRepository: TokenResetSenhaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val sessionRepository: FindByIndexNameSessionRepository<out Session>,
    private val clock: Clock,
) : ConsumirResetSenhaUseCase {
    @Transactional
    override fun executar(command: ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand) {
        validarSenhaForte(command.senhaNova)

        val tokenHash = TokenResetSenha.sha256hex(command.token)
        val token = tokenResetSenhaRepository.findByTokenHash(tokenHash) ?: throw TokenResetSenhaInvalidoException()

        val now = clock.instant()
        if (token.usadoEm != null || token.invalidadoEm != null || token.expiraEm.isBefore(now)) {
            throw TokenResetSenhaInvalidoException()
        }

        val usuario = usuarioRepository.findOneById(token.usuarioId)
        if (!usuario.ativo) throw TokenResetSenhaInvalidoException()

        usuarioRepository.update(
            usuario.copy(
                passwordHash = passwordEncoderPort.encode(command.senhaNova),
                deveAlterarSenha = false,
                updatedAt = now,
            ),
        )

        tokenResetSenhaRepository.update(token.copy(usadoEm = now, updatedAt = now))
        tokenResetSenhaRepository.invalidarTokensAtivos(token.usuarioId)

        // Invalida todas as sessões ativas do usuário para forçar re-login com a nova senha.
        sessionRepository
            .findByIndexNameAndIndexValue(
                FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME,
                usuario.email,
            ).keys
            .forEach { sessionRepository.deleteById(it) }
    }
}
