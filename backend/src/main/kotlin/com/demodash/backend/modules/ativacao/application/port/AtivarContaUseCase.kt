package com.demodash.backend.modules.ativacao.application.port

interface AtivarContaUseCase {
    fun executar(command: AtivarContaCommand)

    data class AtivarContaCommand(
        val token: String,
        val senha: String,
    )
}
