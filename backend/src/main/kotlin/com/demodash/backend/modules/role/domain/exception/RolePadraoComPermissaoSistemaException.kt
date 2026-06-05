package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class RolePadraoComPermissaoSistemaException :
    ApiException(
        message = "Um perfil padrão não pode conter permissões do sistema.",
        httpStatus = HttpStatus.UNPROCESSABLE_ENTITY,
        errorCode = "ROLE_PADRAO_COM_PERMISSAO_SISTEMA",
        userAction =
            "Remova as permissões do sistema antes de marcar o perfil como padrão, " +
                "ou crie um perfil padrão sem essas permissões.",
    )
