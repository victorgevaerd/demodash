package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import java.math.BigDecimal
import java.time.LocalDate

data class PontoSerieResponse(
    val periodo: LocalDate,
    val total: BigDecimal,
)
