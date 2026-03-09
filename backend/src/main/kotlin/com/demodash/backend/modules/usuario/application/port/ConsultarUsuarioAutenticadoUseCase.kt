package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

fun interface ConsultarUsuarioAutenticadoUseCase {
    /**
     * Executa a consulta.
     * @param email O email do usuário a ser buscado.
     * @return O [Usuario] encontrado.
     * @throws com.demodash.backend.common.exception.ResourceNotFoundException Se o usuário não for encontrado.
     */
    fun execute(email: String): Usuario
}
