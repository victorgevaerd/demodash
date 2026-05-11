package com.demodash.backend.modules.ativacao.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class ReenvioLimitExceededException :
    ApiException(
        message = "Limite de reenvios de ativação excedido. Aguarde antes de tentar novamente.",
        httpStatus = HttpStatus.TOO_MANY_REQUESTS,
        errorCode = "REENVIO_LIMITE_EXCEDIDO",
        userAction = "Você atingiu o limite de reenvios. Aguarde alguns minutos e tente novamente.",
    )
