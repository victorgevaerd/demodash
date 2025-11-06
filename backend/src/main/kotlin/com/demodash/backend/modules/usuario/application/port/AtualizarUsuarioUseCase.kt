package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

fun interface AtualizarUsuarioUseCase {
    /**
     * Executa a atualização parcial de um usuário.
     * @param username O username ATUAL do usuário a ser atualizado (identificador da URL).
     * @param command O comando contendo os dados a serem atualizados.
     * @return O [Usuario] atualizado.
     * @throws com.demodash.backend.common.exception.ResourceNotFoundException Se o usuário não for encontrado.
     * @throws com.demodash.backend.common.exception.ConflictException Se o novo email ou username já estiver em uso.
     */
    fun execute(
        username: String,
        command: AtualizarUsuarioCommand,
    ): Usuario

    data class AtualizarUsuarioCommand(
        val username: String?,
        val email: String?,
        val password: String?,
    )
}
