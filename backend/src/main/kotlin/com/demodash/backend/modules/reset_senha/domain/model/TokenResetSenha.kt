package com.demodash.backend.modules.reset_senha.domain.model

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.util.Base64
import java.util.UUID

data class TokenResetSenha(
    val id: UUID,
    val usuarioId: UUID,
    val tokenHash: String,
    val criadoEm: Instant,
    val expiraEm: Instant,
    val usadoEm: Instant?,
    val invalidadoEm: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            usuarioId: UUID,
            tokenClaro: String,
            ttlHoras: Long,
            clock: Clock,
        ): TokenResetSenha {
            val now = clock.instant()
            return TokenResetSenha(
                id = UUID.randomUUID(),
                usuarioId = usuarioId,
                tokenHash = sha256hex(tokenClaro),
                criadoEm = now,
                expiraEm = now.plusSeconds(ttlHoras * 3600),
                usadoEm = null,
                invalidadoEm = null,
                createdAt = now,
                updatedAt = now,
            )
        }

        fun gerarTokenClaro(): String {
            val bytes = ByteArray(32)
            SecureRandom().nextBytes(bytes)
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        }

        fun sha256hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            return digest
                .digest(input.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }
    }
}
