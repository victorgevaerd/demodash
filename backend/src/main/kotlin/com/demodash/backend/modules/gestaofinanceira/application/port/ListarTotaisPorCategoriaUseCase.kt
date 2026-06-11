package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria
import java.time.YearMonth

fun interface ListarTotaisPorCategoriaUseCase {
    fun execute(command: ListarTotaisPorCategoriaCommand): List<TotalPorCategoria>

    data class ListarTotaisPorCategoriaCommand(
        val tipo: TipoTransacao,
        val mes: YearMonth,
    )
}
