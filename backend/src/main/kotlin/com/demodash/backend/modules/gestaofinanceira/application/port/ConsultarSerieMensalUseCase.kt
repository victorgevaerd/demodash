package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalMensal
import java.time.YearMonth

fun interface ConsultarSerieMensalUseCase {
    fun execute(command: ConsultarSerieMensalCommand): List<TotalMensal>

    data class ConsultarSerieMensalCommand(
        val inicio: YearMonth,
        val fim: YearMonth,
    )
}
