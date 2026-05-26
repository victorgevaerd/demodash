package com.demodash.backend.modules.role.domain.model

import java.time.Instant
import java.util.UUID

data class Role(
    val id: UUID,
    val nome: String,
    val descricao: String?,
    val sistema: Boolean,
    val permissions: Set<Permission>,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            nome: String,
            descricao: String?,
            sistema: Boolean = false,
            permissions: Set<Permission>,
            createdAt: Instant,
            updatedAt: Instant,
        ): Role =
            Role(
                id = UUID.randomUUID(),
                nome = nome,
                descricao = descricao,
                sistema = sistema,
                permissions = permissions,
                createdAt = createdAt,
                updatedAt = updatedAt,
            )
    }
}
