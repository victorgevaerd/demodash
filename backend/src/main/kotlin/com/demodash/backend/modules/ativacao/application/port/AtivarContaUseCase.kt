package com.demodash.backend.modules.ativacao.application.port

interface AtivarContaUseCase {
    fun execute(command: AtivarContaCommand)

    data class AtivarContaCommand(
        val token: String,
        val senha: String,
    )
}
