package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class PermissaoSistemaRequerAdminException :
    ApiException(
        message = "Atribuição de permissões do sistema requer privilégios de superusuário.",
        httpStatus = HttpStatus.FORBIDDEN,
        errorCode = "PERMISSAO_SISTEMA_REQUER_ADMIN",
        userAction = "Entre em contato com o administrador do sistema para atribuir permissões críticas.",
    )
