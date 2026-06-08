package com.demodash.backend.modules.transparencia.application.impl

import com.demodash.backend.modules.transparencia.application.port.ConsultarResumoFinanceiroUseCase
import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ConsultarResumoFinanceiroService(
    private val resumoFinanceiroRepository: ResumoFinanceiroRepository,
) : ConsultarResumoFinanceiroUseCase {
    override fun execute(command: ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand): ResumoFinanceiro =
        resumoFinanceiroRepository.consultar(command.filtros)
}
