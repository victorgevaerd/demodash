package com.demodash.backend.modules.transparencia.domain.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import java.time.LocalDate

interface ResumoFinanceiroRepository {
    fun consultar(filtros: ResumoFinanceiroFiltros): ResumoFinanceiro
}

data class ResumoFinanceiroFiltros(
    val dataInicio: LocalDate?,
    val dataFim: LocalDate?,
    val tipo: TipoTransacao?,
    val categoria: CategoriaTransacao?,
)
