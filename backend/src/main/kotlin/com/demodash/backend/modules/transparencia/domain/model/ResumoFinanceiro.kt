package com.demodash.backend.modules.transparencia.domain.model

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import java.math.BigDecimal
import java.time.YearMonth

data class ResumoFinanceiro(
    val totalEntradas: BigDecimal,
    val totalSaidas: BigDecimal,
    val saldo: BigDecimal,
    val porCategoria: List<TotalPorCategoria>,
    val serieMensal: List<TotalMensal>,
)

data class TotalPorCategoria(
    val categoria: CategoriaTransacao,
    val total: BigDecimal,
)

data class TotalMensal(
    val mes: YearMonth,
    val entradas: BigDecimal,
    val saidas: BigDecimal,
)
