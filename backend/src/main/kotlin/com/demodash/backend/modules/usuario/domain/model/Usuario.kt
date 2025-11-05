package com.demodash.backend.modules.usuario.domain.model

import java.time.Clock
import java.time.Instant
import java.util.UUID

class Usuario(
    val id: UUID,
    val username: String,
    val email: String,
    val password: String,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            username: String,
            email: String,
            password: String,
            clock: Clock,
        ): Usuario {
            val now = clock.instant()
            val id = UUID.randomUUID()

            return Usuario(
                id = id,
                username = username,
                email = email,
                password = password,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
