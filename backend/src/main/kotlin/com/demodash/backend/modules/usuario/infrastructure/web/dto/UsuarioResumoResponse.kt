package com.demodash.backend.modules.usuario.infrastructure.web.dto

import java.util.UUID

data class UsuarioResumoResponse(
    val id: UUID,
    val username: String,
    val email: String,
    val ativo: Boolean,
)
