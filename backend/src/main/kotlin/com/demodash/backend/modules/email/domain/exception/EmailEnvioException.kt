package com.demodash.backend.modules.email.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class EmailEnvioException(
    message: String,
) : ApiException(
        message = message,
        httpStatus = HttpStatus.SERVICE_UNAVAILABLE,
        errorCode = "EMAIL_ENVIO_FALHOU",
        userAction =
            "O serviço de email está temporariamente indisponível. " +
                "Por favor, tente novamente em alguns minutos.",
    )
