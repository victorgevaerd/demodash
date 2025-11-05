package com.demodash.backend.common.exception.domain

import org.springframework.http.HttpStatus

/**
 * Classe base para todas as exceções personalizadas da API.
 * Fornece uma estrutura padronizada para erros que serão convertidos em respostas HTTP.
 *
 * @param message A mensagem de erro interna, para fins de log e debug.
 * @param httpStatus O [HttpStatus] que esta exceção deve retornar ao cliente.
 * @param errorCode Um código de erro único para esta classe de problema (ex: "RESOURCE_NOT_FOUND").
 * @param userAction Uma mensagem amigável para o usuário final, sugerindo uma ação corretiva.
 * @param details Detalhes adicionais, como erros de validação (opcional).
 */
abstract class ApiException(
    override val message: String,
    val httpStatus: HttpStatus,
    val errorCode: String,
    val userAction: String,
    val details: Map<String, String>? = null,
) : RuntimeException(message)
