package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal

data class ResumoFinanceiro(
    val saldoAcumulado: BigDecimal,
    val totalReceitas: BigDecimal,
    val totalDespesas: BigDecimal,
)
