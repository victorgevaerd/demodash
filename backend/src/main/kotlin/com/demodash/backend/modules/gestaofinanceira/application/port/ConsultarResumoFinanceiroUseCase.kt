package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.ResumoFinanceiro
import java.time.YearMonth

fun interface ConsultarResumoFinanceiroUseCase {
    fun execute(command: ConsultarResumoFinanceiroCommand): ResumoFinanceiro

    data class ConsultarResumoFinanceiroCommand(
        val mes: YearMonth,
    )
}
