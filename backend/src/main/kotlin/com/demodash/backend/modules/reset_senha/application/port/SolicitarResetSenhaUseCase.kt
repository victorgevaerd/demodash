package com.demodash.backend.modules.reset_senha.application.port

fun interface SolicitarResetSenhaUseCase {
    fun executar(username: String)
}
