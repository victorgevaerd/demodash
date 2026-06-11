package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieMensalUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalMensal
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Service
@Transactional(readOnly = true)
class ConsultarSerieMensalService(
    private val transacaoRepository: TransacaoRepository,
) : ConsultarSerieMensalUseCase {
    override fun execute(command: ConsultarSerieMensalUseCase.ConsultarSerieMensalCommand): List<TotalMensal> {
        if (command.inicio.isAfter(command.fim)) {
            throw ValidacaoException("O início do intervalo não pode ser posterior ao fim.")
        }
        // +1 porque ChronoUnit.MONTHS.between é exclusivo no fim, mas o intervalo inclui o mês final
        val meses = ChronoUnit.MONTHS.between(command.inicio, command.fim) + 1
        if (meses > MAX_MESES) {
            throw ValidacaoException("O intervalo não pode ultrapassar $MAX_MESES meses.")
        }

        val inicio = command.inicio.atDay(1)
        val fim = command.fim.atEndOfMonth()

        val receitasPorMes =
            transacaoRepository
                .somarPorMes(TipoTransacao.ENTRADA, inicio, fim)
                .associateBy { YearMonth.of(it.ano, it.mes) }
        val despesasPorMes =
            transacaoRepository
                .somarPorMes(TipoTransacao.SAIDA, inicio, fim)
                .associateBy { YearMonth.of(it.ano, it.mes) }

        return generateSequence(command.inicio) { it.plusMonths(1) }
            .takeWhile { !it.isAfter(command.fim) }
            .map { mes ->
                TotalMensal(
                    mes = mes,
                    totalReceitas = receitasPorMes[mes]?.total ?: BigDecimal.ZERO,
                    totalDespesas = despesasPorMes[mes]?.total ?: BigDecimal.ZERO,
                )
            }.toList()
    }

    companion object {
        private const val MAX_MESES = 120L
    }
}
