package com.demodash.backend.common.exception

import org.springframework.http.HttpStatus

/**
 * Lançada quando um recurso específico não é encontrado.
 */
class ResourceNotFoundException(
    resourceName: String,
    resourceId: Any,
) : ApiException(
        message = "Recurso '$resourceName' com identificador '$resourceId' não foi encontrado.",
        httpStatus = HttpStatus.NOT_FOUND,
        errorCode = "RESOURCE_NOT_FOUND",
        userAction = "O item que você está tentando acessar não existe ou foi movido.",
    )
