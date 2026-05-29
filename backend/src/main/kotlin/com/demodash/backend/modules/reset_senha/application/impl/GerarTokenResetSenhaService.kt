package com.demodash.backend.modules.reset_senha.application.impl

import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.domain.port.TokenResetSenhaRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Service
@Transactional
class GerarTokenResetSenhaService(
    private val tokenResetSenhaRepository: TokenResetSenhaRepository,
    private val clock: Clock,
    @Value("\${app.reset-senha.token-ttl-horas:48}")
    private val tokenTtlHoras: Long,
) {
    fun execute(usuarioId: UUID): String {
        tokenResetSenhaRepository.invalidarTokensAtivos(usuarioId)
        val tokenClaro = TokenResetSenha.gerarTokenClaro()
        tokenResetSenhaRepository.save(
            TokenResetSenha.create(
                usuarioId = usuarioId,
                tokenClaro = tokenClaro,
                ttlHoras = tokenTtlHoras,
                clock = clock,
            ),
        )
        return tokenClaro
    }
}
