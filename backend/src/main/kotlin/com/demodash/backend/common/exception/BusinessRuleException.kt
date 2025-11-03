package com.demodash.backend.common.exception

import org.springframework.http.HttpStatus

/**
 * Lançada para violações de regras de negócio gerais (ex: "Estoque insuficiente").
 */
class BusinessRuleException(
    message: String,
    userAction: String = "A operação não pôde ser concluída. Verifique os dados e tente novamente.",
) : ApiException(
        message = message,
        httpStatus = HttpStatus.UNPROCESSABLE_ENTITY,
        errorCode = "BUSINESS_RULE_VIOLATION",
        userAction = userAction,
    )
