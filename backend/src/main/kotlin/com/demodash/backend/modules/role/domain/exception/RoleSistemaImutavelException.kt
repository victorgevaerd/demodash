package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class RoleSistemaImutavelException(
    nomeRole: String,
) : ApiException(
        message = "O perfil '$nomeRole' é do sistema e não pode ser modificado ou excluído via API.",
        httpStatus = HttpStatus.FORBIDDEN,
        errorCode = "ROLE_SISTEMA_IMUTAVEL",
        userAction = "Perfis do sistema são gerenciados internamente e não podem ser alterados.",
    )
