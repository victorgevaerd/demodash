package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import java.util.UUID

fun interface BuscarCategoriaUseCase {
    fun execute(id: UUID): CategoriaFinanceira
}
