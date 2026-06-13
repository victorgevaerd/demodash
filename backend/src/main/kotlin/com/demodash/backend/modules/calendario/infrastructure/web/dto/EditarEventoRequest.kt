package com.demodash.backend.modules.calendario.infrastructure.web.dto

import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class EditarEventoRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val titulo: String,
    @field:Size(max = 500)
    val descricao: String? = null,
    @field:NotNull
    val tipo: TipoEvento,
    @field:NotNull
    val dataInicio: Instant,
    val dataFim: Instant? = null,
    val diaInteiro: Boolean = false,
    @field:Size(max = 255)
    val local: String? = null,
    val gestaoId: UUID? = null,
    val participantesIds: Set<UUID> = emptySet(),
)
