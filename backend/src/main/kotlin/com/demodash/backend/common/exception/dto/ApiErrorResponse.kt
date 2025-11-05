package com.demodash.backend.common.exception.dto

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpStatus

/**
 * DTO padrão para respostas de erro da API.
 * @param statusCode O código de status HTTP (ex: 400, 404).
 * @param errorCode Um código programático para o erro (ex: "VALIDATION_ERROR").
 * @param message Descrição técnica/debug do erro.
 * @param userAction (Opcional) Mensagem humanizada para o cliente final.
 * @param details (Opcional) Detalhar um erro de validação de campo específico.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiErrorResponse(
    val statusCode: Int,
    val errorCode: String,
    val message: String,
    val userAction: String? = null,
    val details: List<ValidationErrorDetail>? = null,
) {
    constructor(
        status: HttpStatus,
        errorCode: String,
        message: String,
        userAction: String? = null,
        details: List<ValidationErrorDetail>? = null,
    ) : this(
        statusCode = status.value(),
        errorCode = errorCode,
        message = message,
        userAction = userAction,
        details = details,
    )
}
