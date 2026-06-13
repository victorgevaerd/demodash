package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity

import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_CATEGORIAS_FINANCEIRAS")
class CategoriaFinanceiraEntity(
    @Id
    @Column(name = "ID", nullable = false)
    val id: UUID,
    @Column(name = "NOME", nullable = false, length = 60)
    val nome: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    val tipo: TipoTransacao,
    @Column(name = "DESCRICAO", length = 255)
    val descricao: String?,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = this === other || (other is CategoriaFinanceiraEntity && id == other.id)

    override fun hashCode(): Int = id.hashCode()
}
