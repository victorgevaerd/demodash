package com.demodash.backend.modules.ativacao.application.impl

import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import com.demodash.backend.modules.ativacao.domain.port.TokenAtivacaoRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Service
@Transactional
class GerarTokenAtivacaoService(
    private val tokenAtivacaoRepository: TokenAtivacaoRepository,
    private val clock: Clock,
    @Value("\${app.ativacao.token-ttl-horas:48}")
    private val tokenTtlHoras: Long,
) : GerarTokenAtivacaoUseCase {
    override fun execute(usuarioId: UUID): String {
        tokenAtivacaoRepository.invalidarTokensAtivos(usuarioId)
        val tokenClaro = TokenAtivacao.gerarTokenClaro()
        tokenAtivacaoRepository.save(
            TokenAtivacao.create(
                usuarioId = usuarioId,
                tokenClaro = tokenClaro,
                ttlHoras = tokenTtlHoras,
                clock = clock,
            ),
        )
        return tokenClaro
    }
}
