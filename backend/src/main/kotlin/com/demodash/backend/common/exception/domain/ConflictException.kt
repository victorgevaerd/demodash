package com.demodash.backend.common.exception.domain

import org.springframework.http.HttpStatus

/**
 * Lançada quando uma operação tenta criar um recurso que já existe,
 * causando um conflito (ex: "Usuário 'fulano' já existe").
 */
class ConflictException(
    message: String,
    userAction: String = "Não foi possível concluir a operação pois o recurso já existe.",
    errorCode: String = "RESOURCE_CONFLICT",
) : ApiException(
        message = message,
        httpStatus = HttpStatus.CONFLICT, // 409
        errorCode = errorCode,
        userAction = userAction,
    )
