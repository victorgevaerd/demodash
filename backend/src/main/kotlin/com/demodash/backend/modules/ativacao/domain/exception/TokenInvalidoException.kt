package com.demodash.backend.modules.ativacao.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class TokenInvalidoException :
    ApiException(
        message = "Token de ativação inválido, já utilizado ou expirado.",
        httpStatus = HttpStatus.BAD_REQUEST,
        errorCode = "TOKEN_INVALIDO",
        userAction = "Link de ativação inválido ou expirado. Solicite um novo ao administrador.",
    )
