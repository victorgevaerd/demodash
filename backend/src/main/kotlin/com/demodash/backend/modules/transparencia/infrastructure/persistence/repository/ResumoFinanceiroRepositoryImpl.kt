package com.demodash.backend.modules.transparencia.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.transparencia.domain.model.TotalMensal
import com.demodash.backend.modules.transparencia.domain.model.TotalPorCategoria
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroFiltros
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroRepository
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@Repository("resumoFinanceiroRepositoryImpl")
class ResumoFinanceiroRepositoryImpl(
    private val jpaRepository: ResumoJpaRepository,
) : ResumoFinanceiroRepository {
    override fun consultar(filtros: ResumoFinanceiroFiltros): ResumoFinanceiro {
        val totaisPorTipo =
            jpaRepository
                .totalPorTipo(
                    tipo = filtros.tipo,
                    categoria = filtros.categoria,
                    dataInicio = filtros.dataInicio,
                    dataFim = filtros.dataFim,
                ).associate { row ->
                    row[0] as TipoTransacao to toBigDecimal(row[1])
                }

        val totalEntradas = totaisPorTipo[TipoTransacao.ENTRADA] ?: BigDecimal.ZERO
        val totalSaidas = totaisPorTipo[TipoTransacao.SAIDA] ?: BigDecimal.ZERO
        val saldo = totalEntradas.subtract(totalSaidas)

        val porCategoria =
            jpaRepository
                .totalPorCategoria(
                    tipo = filtros.tipo,
                    categoria = filtros.categoria,
                    dataInicio = filtros.dataInicio,
                    dataFim = filtros.dataFim,
                ).map { row ->
                    TotalPorCategoria(
                        categoria = row[0] as CategoriaTransacao,
                        total = toBigDecimal(row[1]),
                    )
                }

        val serieMensal = buildSerieMensal(filtros)

        return ResumoFinanceiro(
            totalEntradas = totalEntradas,
            totalSaidas = totalSaidas,
            saldo = saldo,
            porCategoria = porCategoria,
            serieMensal = serieMensal,
        )
    }

    private fun buildSerieMensal(filtros: ResumoFinanceiroFiltros): List<TotalMensal> {
        val rows =
            jpaRepository.serieMensal(
                tipo = filtros.tipo?.name,
                categoria = filtros.categoria?.name,
                dataInicio = filtros.dataInicio?.toString(),
                dataFim = filtros.dataFim?.toString(),
            )

        // Agrupa as linhas (mes, tipo, total) em TotalMensal(mes, entradas, saidas)
        val byMes = linkedMapOf<YearMonth, Pair<BigDecimal, BigDecimal>>()
        for (row in rows) {
            // PostgreSQL JDBC retorna date_trunc(...)::date como java.sql.Date, não LocalDate
            val localDate: LocalDate =
                when (val rawDate = row[0]) {
                    is LocalDate -> rawDate
                    is java.sql.Date -> rawDate.toLocalDate()
                    else -> LocalDate.parse(rawDate.toString())
                }
            val mes = YearMonth.from(localDate)
            val tipo = TipoTransacao.valueOf(row[1] as String)
            val total = toBigDecimal(row[2])
            val (entradas, saidas) = byMes[mes] ?: (BigDecimal.ZERO to BigDecimal.ZERO)
            byMes[mes] =
                when (tipo) {
                    TipoTransacao.ENTRADA -> entradas.add(total) to saidas
                    TipoTransacao.SAIDA -> entradas to saidas.add(total)
                }
        }

        return byMes.map { (mes, par) ->
            TotalMensal(mes = mes, entradas = par.first, saidas = par.second)
        }
    }

    private fun toBigDecimal(value: Any): BigDecimal =
        when (value) {
            is BigDecimal -> value
            is Number -> BigDecimal(value.toString())
            else -> BigDecimal(value.toString())
        }
}
