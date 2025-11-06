package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

fun interface CriarUsuarioUseCase {
    /**
     * Executa a lógica de criação de um novo usuário.
     *
     * @param command O comando contendo os dados necessários para criar o usuário (username, email, password).
     * @return O objeto [Usuario] de domínio que foi criado e salvo.
     * @throws com.demodash.backend.common.exception.ConflictException Se o `username` ou `email` já estiverem em uso (case-insensitive).
     * @throws com.demodash.backend.common.exception.BusinessRuleException Para outras violações de regras de negócio.
     */
    fun execute(command: CriarUsuarioCommand): Usuario

    data class CriarUsuarioCommand(
        val username: String,
        val email: String,
        val password: String,
    )
}
