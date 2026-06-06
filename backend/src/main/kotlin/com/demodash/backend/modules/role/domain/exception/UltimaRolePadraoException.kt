package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class UltimaRolePadraoException :
    ApiException(
        message = "O sistema deve ter pelo menos um perfil padrão.",
        httpStatus = HttpStatus.CONFLICT,
        errorCode = "ULTIMA_ROLE_PADRAO",
        userAction = "Crie ou marque outro perfil como padrão antes de realizar esta operação.",
    )
