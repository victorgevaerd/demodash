package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal
import java.time.YearMonth

data class TotalMensal(
    val mes: YearMonth,
    val totalReceitas: BigDecimal,
    val totalDespesas: BigDecimal,
)
