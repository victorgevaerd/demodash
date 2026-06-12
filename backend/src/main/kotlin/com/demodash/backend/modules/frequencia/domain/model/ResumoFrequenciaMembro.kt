package com.demodash.backend.modules.frequencia.domain.model

import java.util.UUID

/**
 * Projeção de agregação da frequência de um membro.
 *
 * [percentual] = [totalPresencas] / [totalRegistros] (0.0 quando [totalRegistros] == 0).
 */
data class ResumoFrequenciaMembro(
    val membroId: UUID,
    val membroNome: String,
    val totalRegistros: Long,
    val totalPresencas: Long,
    val percentual: Double,
) {
    companion object {
        fun calcularPercentual(
            totalPresencas: Long,
            totalRegistros: Long,
        ): Double = if (totalRegistros == 0L) 0.0 else totalPresencas.toDouble() / totalRegistros
    }
}
