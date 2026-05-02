package com.demodash.backend.modules.role.infrastructure.web.dto

import java.util.UUID

data class PermissionResponse(
    val id: UUID,
    val nome: String,
    val sistema: Boolean,
)
