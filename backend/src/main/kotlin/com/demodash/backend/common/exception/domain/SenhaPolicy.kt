package com.demodash.backend.common.exception.domain

fun validarSenhaForte(senha: String) {
    if (senha.length < 12 || !senha.any { it.isLetter() } || !senha.any { it.isDigit() }) {
        throw SenhaFracaException()
    }
}
