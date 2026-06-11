package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieTemporalUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Granularidade
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Service
@Transactional(readOnly = true)
class ConsultarSerieTemporalService(
    private val transacaoRepository: TransacaoRepository,
) : ConsultarSerieTemporalUseCase {
    override fun execute(command: ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand): List<PontoSerie> {
        validarIntervalo(command)
        return when (command.granularidade) {
            Granularidade.DIA -> serieDiaria(command)
            Granularidade.MES -> serieMensal(command)
        }
    }

    private fun validarIntervalo(command: ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand) {
        if (command.inicio.isAfter(command.fim)) {
            throw ValidacaoException("O início do intervalo não pode ser posterior ao fim.")
        }

        when (command.granularidade) {
            Granularidade.DIA -> {
                // +1 porque ChronoUnit.DAYS.between é exclusivo no fim, mas o intervalo inclui o dia final
                val dias = ChronoUnit.DAYS.between(command.inicio, command.fim) + 1
                if (dias > MAX_DIAS) {
                    throw ValidacaoException(
                        "O intervalo não pode ultrapassar $MAX_DIAS dias para granularidade DIA.",
                    )
                }
            }
            Granularidade.MES -> {
                val inicioMes = YearMonth.from(command.inicio)
                val fimMes = YearMonth.from(command.fim)
                // +1 porque ChronoUnit.MONTHS.between é exclusivo no fim, mas o intervalo inclui o mês final
                val meses = ChronoUnit.MONTHS.between(inicioMes, fimMes) + 1
                if (meses > MAX_MESES) {
                    throw ValidacaoException(
                        "O intervalo não pode ultrapassar $MAX_MESES meses para granularidade MES.",
                    )
                }
            }
        }
    }

    private fun serieDiaria(command: ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand): List<PontoSerie> {
        val totaisPorDia =
            transacaoRepository
                .somarPorDia(command.tipo, command.inicio, command.fim)
                .associateBy { it.periodo }

        return generateSequence(command.inicio) { it.plusDays(1) }
            .takeWhile { !it.isAfter(command.fim) }
            .map { dia -> PontoSerie(periodo = dia, total = totaisPorDia[dia]?.total ?: BigDecimal.ZERO) }
            .toList()
    }

    private fun serieMensal(command: ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand): List<PontoSerie> {
        val inicioMes = YearMonth.from(command.inicio)
        val fimMes = YearMonth.from(command.fim)

        val totaisPorMes =
            transacaoRepository
                .somarPorMes(command.tipo, inicioMes.atDay(1), fimMes.atEndOfMonth())
                .associateBy { YearMonth.of(it.ano, it.mes) }

        return generateSequence(inicioMes) { it.plusMonths(1) }
            .takeWhile { !it.isAfter(fimMes) }
            .map { mes -> PontoSerie(periodo = mes.atDay(1), total = totaisPorMes[mes]?.total ?: BigDecimal.ZERO) }
            .toList()
    }

    companion object {
        private const val MAX_DIAS = 366L
        private const val MAX_MESES = 120L
    }
}
