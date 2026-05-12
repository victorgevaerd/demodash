package com.demodash.backend.common.exception.domain

import org.springframework.http.HttpStatus

class SenhaFracaException :
    ApiException(
        message = "A senha não atende aos critérios mínimos de segurança.",
        httpStatus = HttpStatus.BAD_REQUEST,
        errorCode = "SENHA_FRACA",
        userAction = "A senha deve ter pelo menos 12 caracteres, incluindo letras e números.",
        details = mapOf("senha" to "A senha deve ter no mínimo 12 caracteres, com pelo menos uma letra e um dígito."),
    )

fun validarSenhaForte(senha: String) {
    if (senha.length < 12 || !senha.any { it.isLetter() } || !senha.any { it.isDigit() }) {
        throw SenhaFracaException()
    }
}
