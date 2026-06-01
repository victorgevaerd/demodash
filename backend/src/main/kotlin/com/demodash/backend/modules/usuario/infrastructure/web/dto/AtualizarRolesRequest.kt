package com.demodash.backend.modules.usuario.infrastructure.web.dto

import jakarta.validation.constraints.NotNull
import java.util.UUID

data class AtualizarRolesRequest(
    @field:NotNull
    val roleIds: Set<UUID>,
)
