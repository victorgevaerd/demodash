package com.demodash.backend.modules.calendario.application.port

import java.util.UUID

fun interface ExcluirEventoUseCase {
    fun execute(id: UUID)
}
