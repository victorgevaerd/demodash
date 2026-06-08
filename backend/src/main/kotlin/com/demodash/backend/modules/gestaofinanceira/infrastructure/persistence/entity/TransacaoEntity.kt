package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "TB_TRANSACOES_FINANCEIRAS")
data class TransacaoEntity(
    @Id
    @Column(name = "ID", unique = true, nullable = false)
    val id: UUID,
    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    val tipo: TipoTransacao,
    @Enumerated(EnumType.STRING)
    @Column(name = "CATEGORIA", nullable = false, length = 30)
    val categoria: CategoriaTransacao,
    @Column(name = "VALOR", nullable = false, precision = 12, scale = 2)
    val valor: BigDecimal,
    @Column(name = "DESCRICAO", nullable = false, length = 255)
    val descricao: String,
    @Column(name = "DATA", nullable = false)
    val data: LocalDate,
    @Column(name = "COMPROVANTE_URL", length = 500)
    val comprovanteUrl: String?,
    @Column(name = "GESTAO_ID")
    val gestaoId: UUID?,
    @Column(name = "REGISTRADO_POR", nullable = false)
    val registradoPorId: UUID,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = this === other || (other is TransacaoEntity && id == other.id)

    override fun hashCode(): Int = id.hashCode()
}
