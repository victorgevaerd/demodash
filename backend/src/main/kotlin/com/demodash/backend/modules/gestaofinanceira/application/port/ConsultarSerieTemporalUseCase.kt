package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.Granularidade
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import java.time.LocalDate

fun interface ConsultarSerieTemporalUseCase {
    fun execute(command: ConsultarSerieTemporalCommand): List<PontoSerie>

    data class ConsultarSerieTemporalCommand(
        val tipo: TipoTransacao,
        val granularidade: Granularidade,
        val inicio: LocalDate,
        val fim: LocalDate,
    )
}
