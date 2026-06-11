package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal

data class TotalPorCategoria(
    val categoria: CategoriaTransacao,
    val total: BigDecimal,
)
