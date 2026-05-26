package com.demodash.backend.modules.ativacao.application.port

interface ReenviarAtivacaoUseCase {
    fun executar(username: String)
}
