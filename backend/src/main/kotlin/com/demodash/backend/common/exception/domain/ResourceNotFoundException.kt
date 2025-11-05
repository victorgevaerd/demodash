package com.demodash.backend.common.exception.domain

import org.springframework.http.HttpStatus

/**
 * Lançada quando um recurso específico não pode ser encontrado (ex: "Recurso 'Usuário' com identificador '123' não foi encontrado.").
 */
class ResourceNotFoundException(
    resourceName: String,
    resourceId: Any,
) : ApiException(
        message = "Recurso '$resourceName' com identificador '$resourceId' não foi encontrado.",
        httpStatus = HttpStatus.NOT_FOUND, // 404
        errorCode = "RESOURCE_NOT_FOUND",
        userAction = "O item que você está tentando acessar não existe ou foi movido.",
    )
