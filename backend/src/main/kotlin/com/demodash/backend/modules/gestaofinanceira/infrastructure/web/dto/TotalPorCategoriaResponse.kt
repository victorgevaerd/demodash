package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import java.math.BigDecimal

data class TotalPorCategoriaResponse(
    val categoria: CategoriaTransacao,
    val total: BigDecimal,
)
