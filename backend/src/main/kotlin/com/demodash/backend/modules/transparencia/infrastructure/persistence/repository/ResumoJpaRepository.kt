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
     * Totaliza o valor por tipo (ENTRADA/SAIDA) com filtros opcionais.
     * Retorna lista de [Array<Any>] com [tipo, total].
     * Sem COALESCE: GROUP BY garante que SUM nunca é null para linhas retornadas.
     */
    @Query(
        """
        SELECT t.tipo, SUM(t.valor)
        FROM TransacaoEntity t WHERE
        (:tipo IS NULL OR t.tipo = :tipo) AND
        (:categoria IS NULL OR t.categoria = :categoria) AND
        (:dataInicio IS NULL OR t.data >= :dataInicio) AND
        (:dataFim IS NULL OR t.data <= :dataFim)
        GROUP BY t.tipo
        """,
    )
    fun totalPorTipo(
        @Param("tipo") tipo: TipoTransacao?,
        @Param("categoria") categoria: CategoriaTransacao?,
        @Param("dataInicio") dataInicio: LocalDate?,
        @Param("dataFim") dataFim: LocalDate?,
    ): List<Array<Any>>

    /**
     * Totaliza o valor por categoria com filtros opcionais.
     * Retorna lista de [Array<Any>] com [categoria, total].
     * Sem COALESCE: GROUP BY garante que SUM nunca é null para linhas retornadas.
     */
    @Query(
        """
        SELECT t.categoria, SUM(t.valor)
        FROM TransacaoEntity t WHERE
        (:tipo IS NULL OR t.tipo = :tipo) AND
        (:categoria IS NULL OR t.categoria = :categoria) AND
        (:dataInicio IS NULL OR t.data >= :dataInicio) AND
        (:dataFim IS NULL OR t.data <= :dataFim)
        GROUP BY t.categoria
        ORDER BY t.categoria
        """,
    )
    fun totalPorCategoria(
        @Param("tipo") tipo: TipoTransacao?,
        @Param("categoria") categoria: CategoriaTransacao?,
        @Param("dataInicio") dataInicio: LocalDate?,
        @Param("dataFim") dataFim: LocalDate?,
    ): List<Array<Any>>

    /**
     * Série mensal: agrupa por mês (date_trunc PostgreSQL) e tipo.
     * Usa query nativa porque date_trunc não existe em JPQL.
     * Tabela qualificada com schema 'demodash' porque queries nativas ignoram o
     * default_schema do Hibernate.
     * Retorna linhas [mes (java.sql.Date = primeiro dia do mês), tipo (String), total (BigDecimal)].
     */
    @Query(
        nativeQuery = true,
        value = """
        SELECT
            date_trunc('month', t.DATA)::date AS mes,
            t.TIPO AS tipo,
            SUM(t.VALOR) AS total
        FROM demodash.TB_TRANSACOES_FINANCEIRAS t
        WHERE
            (:tipo IS NULL OR t.TIPO = CAST(:tipo AS VARCHAR)) AND
            (:categoria IS NULL OR t.CATEGORIA = CAST(:categoria AS VARCHAR)) AND
            (:dataInicio IS NULL OR t.DATA >= CAST(:dataInicio AS DATE)) AND
            (:dataFim IS NULL OR t.DATA <= CAST(:dataFim AS DATE))
        GROUP BY date_trunc('month', t.DATA), t.TIPO
        ORDER BY date_trunc('month', t.DATA), t.TIPO
        """,
    )
    fun serieMensal(
        @Param("tipo") tipo: String?,
        @Param("categoria") categoria: String?,
        @Param("dataInicio") dataInicio: LocalDate?,
        @Param("dataFim") dataFim: LocalDate?,
    ): List<Array<Any>>
}
