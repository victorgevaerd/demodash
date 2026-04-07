package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario

fun interface ConsultarUsuarioAutenticadoUseCase {
    /**
     * Executa a consulta do usuário associado ao email de uma sessão autenticada.
     *
     * Retorna `null` — em vez de lançar — quando o usuário não for encontrado. Esse cenário
     * é plausível (e sensível em termos de segurança): ocorre quando um usuário foi removido
     * do banco enquanto ainda possuía uma sessão ativa. O chamador (controller) deve tratar
     * isso invalidando a sessão HTTP e retornando 401, nunca 404.
     *
     * @param email O email do usuário a ser buscado.
     * @return O [Usuario] encontrado, ou `null` se não existir.
     */
    fun execute(email: String): Usuario?
}
