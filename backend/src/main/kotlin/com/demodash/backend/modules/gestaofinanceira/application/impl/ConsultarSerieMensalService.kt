package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieMensalUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalMensal
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.YearMonth

@Service
@Transactional(readOnly = true)
class ConsultarSerieMensalService(
    private val transacaoRepository: TransacaoRepository,
) : ConsultarSerieMensalUseCase {
    override fun execute(command: ConsultarSerieMensalUseCase.ConsultarSerieMensalCommand): List<TotalMensal> {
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
}
