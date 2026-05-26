package com.demodash.backend.modules.role.domain.model

import java.util.UUID

data class Permission(
    val id: UUID,
    val nome: String,
    val sistema: Boolean,
)
