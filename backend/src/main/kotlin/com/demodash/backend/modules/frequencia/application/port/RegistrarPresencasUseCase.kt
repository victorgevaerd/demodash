package com.demodash.backend.modules.frequencia.application.port

import java.util.UUID

fun interface RegistrarPresencasUseCase {
    fun execute(command: RegistrarPresencasCommand)

    data class RegistrarPresencasCommand(
        val eventoId: UUID,
        val registradoPorId: UUID,
        val presencas: List<ItemPresenca>,
    )

    data class ItemPresenca(
        val membroId: UUID,
        val presente: Boolean,
    )
}
