package com.demodash.backend.modules.transparencia.infrastructure.web.dto

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import java.math.BigDecimal

data class ResumoFinanceiroResponse(
    val totalEntradas: BigDecimal,
    val totalSaidas: BigDecimal,
    val saldo: BigDecimal,
    val porCategoria: List<TotalPorCategoriaResponse>,
    val serieMensal: List<TotalMensalResponse>,
)

data class TotalPorCategoriaResponse(
    val categoria: CategoriaTransacao,
    val total: BigDecimal,
)

data class TotalMensalResponse(
    /** Formato "yyyy-MM", ex.: "2026-03" */
    val mes: String,
    val entradas: BigDecimal,
    val saidas: BigDecimal,
)
