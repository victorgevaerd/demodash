package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.CategoriaFinanceiraEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CategoriaFinanceiraJpaRepository : JpaRepository<CategoriaFinanceiraEntity, UUID> {
    fun findAllByOrderByNomeAsc(): List<CategoriaFinanceiraEntity>

    fun findAllByTipoOrderByNomeAsc(tipo: TipoTransacao): List<CategoriaFinanceiraEntity>

    fun existsByNomeIgnoreCaseAndTipo(
        nome: String,
        tipo: TipoTransacao,
    ): Boolean

    fun existsByNomeIgnoreCaseAndTipoAndIdNot(
        nome: String,
        tipo: TipoTransacao,
        id: UUID,
    ): Boolean
}
