package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.UUID

interface TransacaoJpaRepository : JpaRepository<TransacaoEntity, UUID> {
    @Query(
        """
        SELECT t FROM TransacaoEntity t WHERE
        (:tipo IS NULL OR t.tipo = :tipo) AND
        (:categoria IS NULL OR t.categoria = :categoria) AND
        (:dataInicio IS NULL OR t.data >= :dataInicio) AND
        (:dataFim IS NULL OR t.data <= :dataFim)
        ORDER BY t.data DESC, t.createdAt DESC
        """,
    )
    fun findAllWithFilters(
        @Param("tipo") tipo: TipoTransacao?,
        @Param("categoria") categoria: CategoriaTransacao?,
        @Param("dataInicio") dataInicio: LocalDate?,
        @Param("dataFim") dataFim: LocalDate?,
        pageable: Pageable,
    ): Page<TransacaoEntity>
}
