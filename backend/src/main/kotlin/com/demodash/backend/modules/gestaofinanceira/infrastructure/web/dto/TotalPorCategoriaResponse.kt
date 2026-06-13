package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import java.math.BigDecimal
import java.util.UUID

data class TotalPorCategoriaResponse(
    val categoriaId: UUID,
    val categoriaNome: String,
    val total: BigDecimal,
)
