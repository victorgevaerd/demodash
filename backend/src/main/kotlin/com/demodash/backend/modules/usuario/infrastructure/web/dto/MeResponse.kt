package com.demodash.backend.modules.usuario.infrastructure.web.dto

import java.time.Instant
import java.util.UUID

data class MeResponse(
    val id: UUID,
    val username: String,
    val email: String,
    val superuser: Boolean,
    val ativo: Boolean,
    val deveAlterarSenha: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)
