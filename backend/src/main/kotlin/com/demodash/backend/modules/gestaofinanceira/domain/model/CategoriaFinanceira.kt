package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.time.Clock
import java.time.Instant
import java.util.UUID

data class CategoriaFinanceira(
    val id: UUID,
    val nome: String,
    val tipo: TipoTransacao,
    val descricao: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            nome: String,
            tipo: TipoTransacao,
            descricao: String?,
            clock: Clock,
        ): CategoriaFinanceira {
            val now = Instant.now(clock)
            return CategoriaFinanceira(
                id = UUID.randomUUID(),
                nome = nome,
                tipo = tipo,
                descricao = descricao,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
