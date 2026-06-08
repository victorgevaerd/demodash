package com.demodash.backend.modules.transparencia.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.transparencia.domain.model.TotalMensal
import com.demodash.backend.modules.transparencia.domain.model.TotalPorCategoria
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroFiltros
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroRepository
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.YearMonth

@Repository("resumoFinanceiroRepositoryImpl")
class ResumoFinanceiroRepositoryImpl(
    private val jpaRepository: ResumoJpaRepository,
) : ResumoFinanceiroRepository {
    override fun consultar(filtros: ResumoFinanceiroFiltros): ResumoFinanceiro {
        val transacoes =
            jpaRepository.findAllFiltered(
                tipo = filtros.tipo,
                categoria = filtros.categoria,
                dataInicio = filtros.dataInicio,
                dataFim = filtros.dataFim,
            )

        val totalEntradas = transacoes.somarPorTipo(TipoTransacao.ENTRADA)
        val totalSaidas = transacoes.somarPorTipo(TipoTransacao.SAIDA)

        val porCategoria =
            transacoes
                .groupBy { it.categoria }
                .map { (categoria, items) ->
                    TotalPorCategoria(categoria = categoria, total = items.somarValores())
                }
                .sortedBy { it.categoria.name }

        val serieMensal =
            transacoes
                .groupBy { YearMonth.from(it.data) }
                .entries
                .sortedBy { it.key }
                .map { (mes, items) ->
                    TotalMensal(
                        mes = mes,
                        entradas = items.somarPorTipo(TipoTransacao.ENTRADA),
                        saidas = items.somarPorTipo(TipoTransacao.SAIDA),
                    )
                }

        return ResumoFinanceiro(
            totalEntradas = totalEntradas,
            totalSaidas = totalSaidas,
            saldo = totalEntradas.subtract(totalSaidas),
            porCategoria = porCategoria,
            serieMensal = serieMensal,
        )
    }

    private fun List<TransacaoEntity>.somarPorTipo(tipo: TipoTransacao): BigDecimal =
        filter { it.tipo == tipo }.somarValores()

    private fun List<TransacaoEntity>.somarValores(): BigDecimal =
        fold(BigDecimal.ZERO) { acc, t -> acc.add(t.valor) }
}
