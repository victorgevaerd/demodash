package com.demodash.backend.modules.transparencia.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.UUID

interface ResumoJpaRepository : JpaRepository<TransacaoEntity, UUID> {
    /**
     * Retorna todas as transações que satisfazem os filtros opcionais.
     * A agregação (entradas/saídas/por-categoria/série mensal) é feita em Kotlin,
     * evitando dependências de JPQL aggregate e native queries com tipos de data.
     */
    @Query(
        """
        SELECT t FROM TransacaoEntity t WHERE
        (:tipo IS NULL OR t.tipo = :tipo) AND
        (:categoria IS NULL OR t.categoria = :categoria) AND
        (:dataInicio IS NULL OR t.data >= :dataInicio) AND
        (:dataFim IS NULL OR t.data <= :dataFim)
        ORDER BY t.data ASC
        """,
    )
    fun findAllFiltered(
        @Param("tipo") tipo: TipoTransacao?,
        @Param("categoria") categoria: CategoriaTransacao?,
        @Param("dataInicio") dataInicio: LocalDate?,
        @Param("dataFim") dataFim: LocalDate?,
    ): List<TransacaoEntity>
}
