package com.demodash.backend.modules.reset_senha.infrastructure.persistence.repository

import com.demodash.backend.modules.reset_senha.infrastructure.persistence.entity.TokenResetSenhaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface TokenResetSenhaJpaRepository : JpaRepository<TokenResetSenhaEntity, UUID> {
    fun findByTokenHash(tokenHash: String): TokenResetSenhaEntity?

    @Modifying
    @Query(
        value = """
            UPDATE demodash.TB_TOKENS_RESET_SENHA
            SET INVALIDADO_EM = :agora, UPDATED_AT = :agora
            WHERE USUARIO_ID = :usuarioId
              AND USADO_EM IS NULL
              AND INVALIDADO_EM IS NULL
        """,
        nativeQuery = true,
    )
    fun invalidarTokensAtivos(
        @Param("usuarioId") usuarioId: UUID,
        @Param("agora") agora: Instant,
    )
}
