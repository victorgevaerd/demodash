package com.demodash.backend.modules.calendario.application.port

import com.demodash.backend.modules.calendario.domain.model.Evento
import java.util.UUID

fun interface ConsultarEventoUseCase {
    fun execute(id: UUID): Evento
}
