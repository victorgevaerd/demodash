package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import java.math.BigDecimal

data class ResumoFinanceiroResponse(
    val saldoAcumulado: BigDecimal,
    val totalReceitas: BigDecimal,
    val totalDespesas: BigDecimal,
)
