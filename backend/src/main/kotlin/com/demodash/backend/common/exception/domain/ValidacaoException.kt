package com.demodash.backend.common.exception.domain

import org.springframework.http.HttpStatus

class ValidacaoException(
    message: String,
    userAction: String = "Verifique os dados informados e tente novamente.",
    details: Map<String, String>? = null,
) : ApiException(
        message = message,
        httpStatus = HttpStatus.BAD_REQUEST,
        errorCode = "VALIDACAO",
        userAction = userAction,
        details = details,
    )
