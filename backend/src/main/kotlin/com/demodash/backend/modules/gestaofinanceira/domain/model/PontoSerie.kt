package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class PontoSerie(
    val periodo: LocalDate,
    val total: BigDecimal,
)
