package com.demodash.backend.modules.reset_senha.infrastructure.persistence.repository

import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.domain.port.TokenResetSenhaRepository
import com.demodash.backend.modules.reset_senha.infrastructure.persistence.mapper.TokenResetSenhaPersistenceMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Repository("tokenResetSenhaRepositoryImpl")
@Transactional
class TokenResetSenhaRepositoryImpl(
    private val jpaRepository: TokenResetSenhaJpaRepository,
    private val mapper: TokenResetSenhaPersistenceMapper,
    private val clock: Clock,
) : TokenResetSenhaRepository {
    override fun save(token: TokenResetSenha): TokenResetSenha =
        mapper.toDomain(jpaRepository.save(mapper.toEntity(token)))

    override fun update(token: TokenResetSenha): TokenResetSenha =
        mapper.toDomain(jpaRepository.save(mapper.toEntity(token)))

    override fun findByTokenHash(tokenHash: String): TokenResetSenha? =
        jpaRepository.findByTokenHash(tokenHash)?.let { mapper.toDomain(it) }

    override fun invalidarTokensAtivos(usuarioId: UUID) {
        jpaRepository.invalidarTokensAtivos(usuarioId, clock.instant())
    }
}
