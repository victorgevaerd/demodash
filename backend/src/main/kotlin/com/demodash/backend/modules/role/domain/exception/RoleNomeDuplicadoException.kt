package com.demodash.backend.modules.role.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import org.springframework.http.HttpStatus

class RoleNomeDuplicadoException(
    nome: String,
) : ApiException(
        message = "Já existe um perfil com o nome '$nome' (comparação sem distinção de maiúsculas/minúsculas).",
        httpStatus = HttpStatus.CONFLICT,
        errorCode = "ROLE_NOME_DUPLICADO",
        userAction = "Escolha um nome diferente para o perfil.",
    )
