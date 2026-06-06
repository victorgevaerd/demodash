package com.demodash.backend.modules.role.infrastructure.web.dto

import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.common.security.serialization.SensitiveField
import java.time.Instant
import java.util.UUID

data class RoleResponse(
    val id: UUID,
    val nome: String,
    val descricao: String?,
    val sistema: Boolean,
    val padrao: Boolean,
    @get:SensitiveField(authority = [Permissao.PERMISSION_LISTAR, Permissao.ROLE_EDITAR])
    val permissions: List<PermissionResponse>?,
    val createdAt: Instant,
    val updatedAt: Instant,
)
