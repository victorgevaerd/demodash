package com.demodash.backend.modules.role.infrastructure.web.dto

import jakarta.validation.constraints.NotNull
import java.util.UUID

data class AtualizarUsuariosDoRoleRequest(
    @field:NotNull
    val usuarioIds: Set<UUID>,
)
