package com.demodash.backend.modules.ativacao.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class UsuarioBloqueadoException :
    ApiException(
        message = "O usuário está bloqueado e não pode receber um novo link de ativação.",
        httpStatus = HttpStatus.FORBIDDEN,
        errorCode = "USUARIO_BLOQUEADO",
        userAction = "Esta conta está suspensa. Entre em contato com um administrador.",
    )
