package com.demodash.backend.modules.ativacao.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class UsuarioJaAtivoException :
    ApiException(
        message = "O usuário já está ativo e não pode receber um novo link de ativação.",
        httpStatus = HttpStatus.CONFLICT,
        errorCode = "USUARIO_JA_ATIVO",
        userAction = "Este usuário já está ativo. Acesse o sistema com suas credenciais.",
    )
