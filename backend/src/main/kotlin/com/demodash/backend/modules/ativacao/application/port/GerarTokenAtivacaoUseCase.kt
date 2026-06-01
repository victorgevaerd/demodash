package com.demodash.backend.modules.ativacao.application.port

import java.util.UUID

interface GerarTokenAtivacaoUseCase {
    fun execute(usuarioId: UUID): String
}
