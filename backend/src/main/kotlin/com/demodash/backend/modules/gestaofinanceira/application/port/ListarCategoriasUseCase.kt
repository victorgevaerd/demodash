package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao

fun interface ListarCategoriasUseCase {
    fun execute(tipo: TipoTransacao?): List<CategoriaFinanceira>
}
