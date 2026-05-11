package com.demodash.backend.modules.usuario.infrastructure.web.dto

import java.time.Instant
import java.util.UUID

data class UsuarioResponse(
    val id: UUID,
    val username: String,
    val email: String,
    val ativo: Boolean,
    val statusMembro: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)
