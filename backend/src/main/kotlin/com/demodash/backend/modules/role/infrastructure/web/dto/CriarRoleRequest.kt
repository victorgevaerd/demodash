package com.demodash.backend.modules.role.infrastructure.web.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.util.UUID

data class CriarRoleRequest(
    @field:NotBlank(message = "O nome do perfil é obrigatório.")
    @field:Size(min = 3, max = 60, message = "O nome deve ter entre 3 e 60 caracteres.")
    @field:Pattern(
        regexp = "^[\\p{L}\\p{N}_\\- ]+$",
        message = "O nome deve conter apenas letras, números, espaços, hifens ou underscores.",
    )
    val nome: String,
    @field:Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    val descricao: String?,
    @field:NotNull(message = "A lista de permissões é obrigatória.")
    @field:Size(min = 1, message = "Selecione ao menos uma permissão.")
    val permissionIds: Set<UUID>,
    val sistema: Boolean = false,
    val padrao: Boolean = false,
)
