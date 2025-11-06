package com.demodash.backend.modules.usuario.infrastructure.web.dto

data class AtualizarUsuarioRequest(
    val username: String?,
    val email: String?,
    val password: String?,
)
