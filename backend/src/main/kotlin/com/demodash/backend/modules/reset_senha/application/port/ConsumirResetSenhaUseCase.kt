package com.demodash.backend.modules.reset_senha.application.port

fun interface ConsumirResetSenhaUseCase {
    fun execute(command: ConsumirResetSenhaCommand)

    data class ConsumirResetSenhaCommand(
        val token: String,
        val senhaNova: String,
    )
}
