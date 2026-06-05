package com.demodash.backend.modules.calendario.infrastructure.web.dto

import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import jakarta.validation.constraints.Size
import java.time.Instant

data class EditarEventoRequest(
    @field:Size(max = 150)
    val titulo: String? = null,
    @field:Size(max = 500)
    val descricao: String? = null,
    val tipo: TipoEvento? = null,
    val dataInicio: Instant? = null,
    val dataFim: Instant? = null,
    val diaInteiro: Boolean? = null,
    @field:Size(max = 255)
    val local: String? = null,
)
