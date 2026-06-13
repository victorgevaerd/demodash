package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class CriarCategoriaRequest(
    @field:NotBlank(message = "O nome da categoria é obrigatório.")
    @field:Size(min = 1, max = 60, message = "O nome deve ter entre 1 e 60 caracteres.")
    val nome: String,
    @field:NotNull(message = "O tipo da categoria é obrigatório.")
    val tipo: TipoTransacao,
    @field:Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    val descricao: String? = null,
)
