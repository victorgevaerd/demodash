package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import java.util.UUID

fun interface ConsultarTransacaoUseCase {
    fun execute(id: UUID): Transacao
}
