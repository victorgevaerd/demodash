package com.demodash.backend.modules.ativacao.infrastructure.persistence.repository

import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import com.demodash.backend.modules.ativacao.domain.port.TokenAtivacaoRepository
import com.demodash.backend.modules.ativacao.infrastructure.persistence.mapper.TokenAtivacaoPersistenceMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Repository("tokenAtivacaoRepositoryImpl")
@Transactional
class TokenAtivacaoRepositoryImpl(
    private val jpaRepository: TokenAtivacaoJpaRepository,
    private val mapper: TokenAtivacaoPersistenceMapper,
    private val clock: Clock,
) : TokenAtivacaoRepository {
    override fun save(token: TokenAtivacao): TokenAtivacao {
        val entity = jpaRepository.save(mapper.toEntity(token))
        return mapper.toDomain(entity)
    }

    override fun update(token: TokenAtivacao): TokenAtivacao {
        val entity = jpaRepository.save(mapper.toEntity(token))
        return mapper.toDomain(entity)
    }

    override fun findByTokenHash(tokenHash: String): TokenAtivacao? =
        jpaRepository.findByTokenHash(tokenHash)?.let { mapper.toDomain(it) }

    override fun invalidarTokensAtivos(usuarioId: UUID) {
        jpaRepository.invalidarTokensAtivos(usuarioId, clock.instant())
    }
}
