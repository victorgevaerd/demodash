package com.demodash.backend.modules.frequencia.application.port

import com.demodash.backend.modules.frequencia.domain.model.ItemChamadaEvento
import java.util.UUID

fun interface ConsultarChamadaEventoUseCase {
    /** Retorna todos os membros com status de presença (null = não marcado) para o evento. */
    fun execute(eventoId: UUID): List<ItemChamadaEvento>
}
