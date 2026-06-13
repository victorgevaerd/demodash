package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal
import java.util.UUID

data class TotalPorCategoria(
    val categoriaId: UUID,
    val categoriaNome: String,
    val total: BigDecimal,
)
