package com.demodash.backend.modules.reset_senha.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class TokenResetSenhaInvalidoException :
    ApiException(
        message = "Token de reset de senha inválido, expirado ou já utilizado.",
        httpStatus = HttpStatus.BAD_REQUEST,
        errorCode = "TOKEN_INVALIDO",
        userAction = "Link de reset inválido ou expirado. Solicite um novo ao administrador.",
    )
