package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarResumoFinanceiroUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ConsultarResumoFinanceiroService(
    private val transacaoRepository: TransacaoRepository,
) : ConsultarResumoFinanceiroUseCase {
    override fun execute(command: ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand): ResumoFinanceiro {
        val inicio = command.mes.atDay(1)
        val fim = command.mes.atEndOfMonth()

        val saldoAcumulado =
            transacaoRepository.somar(TipoTransacao.ENTRADA, null, fim) -
                transacaoRepository.somar(TipoTransacao.SAIDA, null, fim)
        val totalReceitas = transacaoRepository.somar(TipoTransacao.ENTRADA, inicio, fim)
        val totalDespesas = transacaoRepository.somar(TipoTransacao.SAIDA, inicio, fim)

        return ResumoFinanceiro(
            saldoAcumulado = saldoAcumulado,
            totalReceitas = totalReceitas,
            totalDespesas = totalDespesas,
        )
    }
}
