package com.demodash.backend.modules.frequencia.infrastructure.web.dto

import java.util.UUID

data class ResumoFrequenciaMembroResponse(
    val membroId: UUID,
    val membroNome: String,
    val totalRegistros: Long,
    val totalPresencas: Long,
    val percentual: Double,
)
