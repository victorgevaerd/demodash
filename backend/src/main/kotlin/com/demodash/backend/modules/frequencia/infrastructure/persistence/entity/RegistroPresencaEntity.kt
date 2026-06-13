package com.demodash.backend.modules.frequencia.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_FREQUENCIAS")
data class RegistroPresencaEntity(
    @Id
    @Column(name = "ID", unique = true, nullable = false)
    val id: UUID,
    @Column(name = "EVENTO_ID", nullable = false)
    val eventoId: UUID,
    @Column(name = "MEMBRO_ID", nullable = false)
    val membroId: UUID,
    @Column(name = "PRESENTE", nullable = false)
    val presente: Boolean,
    @Column(name = "REGISTRADO_POR", nullable = false)
    val registradoPorId: UUID,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = this === other || (other is RegistroPresencaEntity && id == other.id)

    override fun hashCode(): Int = id.hashCode()
}
