package com.demodash.backend.modules.calendario.infrastructure.persistence.entity

import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table
import org.hibernate.annotations.BatchSize
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_EVENTOS")
data class EventoEntity(
    @Id
    @Column(name = "ID", unique = true, nullable = false)
    val id: UUID,
    @Column(name = "TITULO", nullable = false, length = 150)
    val titulo: String,
    @Column(name = "DESCRICAO", length = 500)
    val descricao: String?,
    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    val tipo: TipoEvento,
    @Column(name = "DATA_INICIO", nullable = false)
    val dataInicio: Instant,
    @Column(name = "DATA_FIM")
    val dataFim: Instant?,
    @Column(name = "DIA_INTEIRO", nullable = false)
    val diaInteiro: Boolean,
    @Column(name = "LOCAL", length = 255)
    val local: String?,
    @Column(name = "GESTAO_ID")
    val gestaoId: UUID?,
    @Column(name = "CRIADO_POR", nullable = false)
    val criadoPorId: UUID,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
) {
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "RL_EVENTO_PARTICIPANTES", joinColumns = [JoinColumn(name = "EVENTO_ID")])
    @Column(name = "MEMBRO_ID")
    @BatchSize(size = 50)
    var participantesIds: MutableSet<UUID> = mutableSetOf()

    override fun equals(other: Any?): Boolean = this === other || (other is EventoEntity && id == other.id)

    override fun hashCode(): Int = id.hashCode()
}
