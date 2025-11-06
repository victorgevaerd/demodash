package com.demodash.backend.modules.usuario.domain.model

import java.time.Clock
import java.time.Instant
import java.util.UUID

data class Usuario(
    val id: UUID,
    val username: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            username: String,
            email: String,
            passwordHash: String,
            clock: Clock,
        ): Usuario {
            val now = clock.instant()
            val id = UUID.randomUUID()

            return Usuario(
                id = id,
                username = username,
                email = email,
                passwordHash = passwordHash,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
