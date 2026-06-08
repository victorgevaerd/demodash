package com.demodash.backend.modules.gestaofinanceira.application.port

import java.util.UUID

fun interface ExcluirTransacaoUseCase {
    fun execute(id: UUID)
}
