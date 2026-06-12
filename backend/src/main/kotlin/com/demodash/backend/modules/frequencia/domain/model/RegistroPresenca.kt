package com.demodash.backend.modules.frequencia.domain.model

import java.time.Clock
import java.time.Instant
import java.util.UUID

data class RegistroPresenca(
    val id: UUID,
    val eventoId: UUID,
    val membroId: UUID,
    val presente: Boolean,
    val registradoPorId: UUID,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun create(
            eventoId: UUID,
            membroId: UUID,
            presente: Boolean,
            registradoPorId: UUID,
            clock: Clock,
        ): RegistroPresenca {
            val now = clock.instant()
            return RegistroPresenca(
                id = UUID.randomUUID(),
                eventoId = eventoId,
                membroId = membroId,
                presente = presente,
                registradoPorId = registradoPorId,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
