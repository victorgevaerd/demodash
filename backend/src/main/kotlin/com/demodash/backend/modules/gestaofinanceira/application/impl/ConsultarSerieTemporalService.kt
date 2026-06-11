package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieTemporalUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Granularidade
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.YearMonth

@Service
@Transactional(readOnly = true)
class ConsultarSerieTemporalService(
    private val transacaoRepository: TransacaoRepository,
) : ConsultarSerieTemporalUseCase {
    override fun execute(command: ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand): List<PontoSerie> =
        when (command.granularidade) {
            Granularidade.DIA -> serieDiaria(command)
            Granularidade.MES -> serieMensal(command)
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
        val totaisPorMes =
            transacaoRepository
                .somarPorMes(command.tipo, command.inicio, command.fim)
                .associateBy { YearMonth.of(it.ano, it.mes) }

        val inicioMes = YearMonth.from(command.inicio)
        val fimMes = YearMonth.from(command.fim)

        return generateSequence(inicioMes) { it.plusMonths(1) }
            .takeWhile { !it.isAfter(fimMes) }
            .map { mes -> PontoSerie(periodo = mes.atDay(1), total = totaisPorMes[mes]?.total ?: BigDecimal.ZERO) }
            .toList()
    }
}
