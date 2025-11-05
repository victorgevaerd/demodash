package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

fun interface ConsultarUsuarioUseCase {
    /**
     * Executa a consulta.
     * @param username O username do usuário a ser buscado.
     * @return O [Usuario] encontrado.
     * @throws com.demodash.backend.common.exception.ResourceNotFoundException Se o usuário não for encontrado.
     */
    fun execute(username: String): Usuario
}
