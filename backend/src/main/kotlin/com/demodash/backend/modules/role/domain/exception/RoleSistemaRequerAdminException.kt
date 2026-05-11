package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class RoleSistemaRequerAdminException :
    ApiException(
        message = "Atribuição de perfis do sistema requer privilégios de superusuário.",
        httpStatus = HttpStatus.FORBIDDEN,
        errorCode = "ROLE_SISTEMA_REQUER_ADMIN",
        userAction = "Entre em contato com o administrador do sistema para atribuir perfis críticos.",
    )
