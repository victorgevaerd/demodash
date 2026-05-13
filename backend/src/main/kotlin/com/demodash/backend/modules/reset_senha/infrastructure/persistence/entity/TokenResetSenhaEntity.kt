package com.demodash.backend.modules.reset_senha.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_TOKENS_RESET_SENHA")
data class TokenResetSenhaEntity(
    @Id
    @Column(name = "ID", nullable = false)
    val id: UUID,
    @Column(name = "USUARIO_ID", nullable = false)
    val usuarioId: UUID,
    @Column(name = "TOKEN_HASH", nullable = false, unique = true, length = 64)
    val tokenHash: String,
    @Column(name = "CRIADO_EM", nullable = false, updatable = false)
    val criadoEm: Instant,
    @Column(name = "EXPIRA_EM", nullable = false)
    val expiraEm: Instant,
    @Column(name = "USADO_EM")
    val usadoEm: Instant?,
    @Column(name = "INVALIDADO_EM")
    val invalidadoEm: Instant?,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
)
