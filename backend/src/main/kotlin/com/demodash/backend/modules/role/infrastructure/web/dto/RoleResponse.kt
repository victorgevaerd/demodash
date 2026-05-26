package com.demodash.backend.modules.role.infrastructure.web.dto

import java.time.Instant
import java.util.UUID

data class RoleResponse(
    val id: UUID,
    val nome: String,
    val descricao: String?,
    val sistema: Boolean,
    val permissions: List<PermissionResponse>,
    val createdAt: Instant,
    val updatedAt: Instant,
)
