package com.demodash.backend.modules.role.infrastructure.web.dto

import java.util.UUID

data class RoleResumoResponse(
    val id: UUID,
    val nome: String,
    val sistema: Boolean,
    val padrao: Boolean,
)
