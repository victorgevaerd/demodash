package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoMensalBruto
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

interface TransacaoJpaRepository : JpaRepository<TransacaoEntity, UUID> {
    @Query(
        value = """
        SELECT t FROM TransacaoEntity t JOIN FETCH t.categoria WHERE
        (:tipo IS NULL OR t.tipo = :tipo) AND
        (:categorias IS NULL OR t.categoria.id IN :categorias) AND
        (CAST(:dataInicio AS LocalDate) IS NULL OR t.data >= :dataInicio) AND
        (CAST(:dataFim AS LocalDate) IS NULL OR t.data <= :dataFim)
        """,
        countQuery = """
        SELECT COUNT(t) FROM TransacaoEntity t WHERE
        (:tipo IS NULL OR t.tipo = :tipo) AND
        (:categorias IS NULL OR t.categoria.id IN :categorias) AND
        (CAST(:dataInicio AS LocalDate) IS NULL OR t.data >= :dataInicio) AND
        (CAST(:dataFim AS LocalDate) IS NULL OR t.data <= :dataFim)
        """,
    )
    fun findAllWithFilters(
        @Param("tipo") tipo: TipoTransacao?,
        @Param("categorias") categorias: List<UUID>?,
        @Param("dataInicio") dataInicio: LocalDate?,
        @Param("dataFim") dataFim: LocalDate?,
        pageable: Pageable,
    ): Page<TransacaoEntity>

    @Query("SELECT t FROM TransacaoEntity t JOIN FETCH t.categoria WHERE t.id = :id")
    fun findByIdWithCategoria(
        @Param("id") id: UUID,
    ): TransacaoEntity?

    @Query(
        """
        SELECT COALESCE(SUM(t.valor), 0) FROM TransacaoEntity t WHERE
        t.tipo = :tipo AND
        (CAST(:inicio AS LocalDate) IS NULL OR t.data >= :inicio) AND
        (CAST(:fim AS LocalDate) IS NULL OR t.data <= :fim)
        """,
    )
    fun somar(
        @Param("tipo") tipo: TipoTransacao,
        @Param("inicio") inicio: LocalDate?,
        @Param("fim") fim: LocalDate?,
    ): BigDecimal

    @Query(
        """
        SELECT new com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria(
            c.id, c.nome, SUM(t.valor)
        )
        FROM TransacaoEntity t JOIN t.categoria c WHERE
        t.tipo = :tipo AND
        (CAST(:inicio AS LocalDate) IS NULL OR t.data >= :inicio) AND
        (CAST(:fim AS LocalDate) IS NULL OR t.data <= :fim)
        GROUP BY c.id, c.nome
        """,
    )
    fun somarPorCategoria(
        @Param("tipo") tipo: TipoTransacao,
        @Param("inicio") inicio: LocalDate?,
        @Param("fim") fim: LocalDate?,
    ): List<TotalPorCategoria>

    @Query(
        """
        SELECT new com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie(
            t.data, SUM(t.valor)
        )
        FROM TransacaoEntity t WHERE
        t.tipo = :tipo AND t.data >= :inicio AND t.data <= :fim
        GROUP BY t.data
        ORDER BY t.data
        """,
    )
    fun somarPorDia(
        @Param("tipo") tipo: TipoTransacao,
        @Param("inicio") inicio: LocalDate,
        @Param("fim") fim: LocalDate,
    ): List<PontoSerie>

    @Query(
        """
        SELECT new com.demodash.backend.modules.gestaofinanceira.domain.model.PontoMensalBruto(
            CAST(EXTRACT(YEAR FROM t.data) AS integer),
            CAST(EXTRACT(MONTH FROM t.data) AS integer),
            SUM(t.valor)
        )
        FROM TransacaoEntity t WHERE
        t.tipo = :tipo AND t.data >= :inicio AND t.data <= :fim
        GROUP BY EXTRACT(YEAR FROM t.data), EXTRACT(MONTH FROM t.data)
        ORDER BY EXTRACT(YEAR FROM t.data), EXTRACT(MONTH FROM t.data)
        """,
    )
    fun somarPorMes(
        @Param("tipo") tipo: TipoTransacao,
        @Param("inicio") inicio: LocalDate,
        @Param("fim") fim: LocalDate,
    ): List<PontoMensalBruto>

    fun countByCategoriaId(categoriaId: UUID): Long
}
