package com.demodash.backend.modules.usuario.infrastructure.web.dto

data class CriarUsuarioRequest(
    val username: String,
    val email: String,
    val password: String,
)
