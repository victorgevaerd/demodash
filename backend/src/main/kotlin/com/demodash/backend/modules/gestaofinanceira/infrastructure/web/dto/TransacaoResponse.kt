package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class TransacaoResponse(
    val id: UUID,
    val tipo: TipoTransacao,
    val categoria: CategoriaTransacao,
    val valor: BigDecimal,
    val descricao: String,
    val data: LocalDate,
    val comprovanteUrl: String?,
    val gestaoId: UUID?,
    val registradoPorId: UUID,
    val createdAt: Instant,
    val updatedAt: Instant,
)
