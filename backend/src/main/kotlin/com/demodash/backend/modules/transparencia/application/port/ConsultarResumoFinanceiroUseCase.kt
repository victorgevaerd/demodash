package com.demodash.backend.modules.transparencia.application.port

import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroFiltros

fun interface ConsultarResumoFinanceiroUseCase {
    fun execute(command: ConsultarResumoFinanceiroCommand): ResumoFinanceiro

    data class ConsultarResumoFinanceiroCommand(
        val filtros: ResumoFinanceiroFiltros,
    )
}
