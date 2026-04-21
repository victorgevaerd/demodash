package com.demodash.backend.modules.auth.application.port

interface AlterarSenhaUseCase {
    fun execute(command: AlterarSenhaCommand)

    data class AlterarSenhaCommand(
        val email: String,
        val senhaAtual: String,
        val senhaNova: String,
    )
}
