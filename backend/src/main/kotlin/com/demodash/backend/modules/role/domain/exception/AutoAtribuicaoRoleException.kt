package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class AutoAtribuicaoRoleException :
    ApiException(
        message = "Um usuário não pode alterar os próprios perfis.",
        httpStatus = HttpStatus.FORBIDDEN,
        errorCode = "AUTO_ATRIBUICAO_ROLE_NEGADA",
        userAction = "Solicite a outro administrador que realize a alteração dos seus perfis.",
    )
