package com.demodash.backend.modules.frequencia.application.port

import com.demodash.backend.modules.frequencia.domain.model.HistoricoFrequenciaMembro
import java.util.UUID

fun interface ConsultarFrequenciaMembroUseCase {
    /** Retorna histórico e resumo de frequência de um membro arbitrário (gated FREQUENCIA:LER_TODOS). */
    fun execute(membroId: UUID): HistoricoFrequenciaMembro
}
