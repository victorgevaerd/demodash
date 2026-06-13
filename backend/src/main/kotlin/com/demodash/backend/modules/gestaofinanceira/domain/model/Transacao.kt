package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class Transacao(
    val id: UUID,
    val tipo: TipoTransacao,
    val categoria: CategoriaFinanceira,
    val valor: BigDecimal,
    val descricao: String,
    val data: LocalDate,
    val comprovanteUrl: String?,
    val registradoPorId: UUID,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            tipo: TipoTransacao,
            categoria: CategoriaFinanceira,
            valor: BigDecimal,
            descricao: String,
            data: LocalDate,
            comprovanteUrl: String?,
            registradoPorId: UUID,
            clock: Clock,
        ): Transacao {
            val now = clock.instant()
            return Transacao(
                id = UUID.randomUUID(),
                tipo = tipo,
                categoria = categoria,
                valor = valor,
                descricao = descricao,
                data = data,
                comprovanteUrl = comprovanteUrl,
                registradoPorId = registradoPorId,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
