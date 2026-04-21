package com.demodash.backend.modules.usuario.domain.model

import java.time.Clock
import java.time.Instant
import java.util.UUID

data class Usuario(
    val id: UUID,
    val username: String,
    val email: String,
    val passwordHash: String,
    val superuser: Boolean = false,
    val ativo: Boolean = false,
    val deveAlterarSenha: Boolean = false,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            username: String,
            email: String,
            passwordHash: String,
            clock: Clock,
            superuser: Boolean = false,
            ativo: Boolean = false,
            deveAlterarSenha: Boolean = false,
        ): Usuario {
            val now = clock.instant()
            return Usuario(
                id = UUID.randomUUID(),
                username = username,
                email = email,
                passwordHash = passwordHash,
                superuser = superuser,
                ativo = ativo,
                deveAlterarSenha = deveAlterarSenha,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
