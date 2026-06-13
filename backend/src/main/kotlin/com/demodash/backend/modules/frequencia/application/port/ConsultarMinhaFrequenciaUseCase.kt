package com.demodash.backend.modules.frequencia.application.port

import com.demodash.backend.modules.frequencia.domain.model.HistoricoFrequenciaMembro
import java.util.UUID

fun interface ConsultarMinhaFrequenciaUseCase {
    /** Retorna histórico e resumo de frequência do próprio membro (via membroId do principal). */
    fun execute(membroId: UUID): HistoricoFrequenciaMembro
}
