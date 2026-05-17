package com.demodash.backend.common.exception.domain

import org.springframework.http.HttpStatus

class OperacaoInvalidaException(
    message: String,
    userAction: String,
    errorCode: String = "OPERACAO_INVALIDA",
) : ApiException(
        message = message,
        httpStatus = HttpStatus.CONFLICT,
        errorCode = errorCode,
        userAction = userAction,
    )
