package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import java.math.BigDecimal

data class TotalMensalResponse(
    val mes: String,
    val totalReceitas: BigDecimal,
    val totalDespesas: BigDecimal,
)
