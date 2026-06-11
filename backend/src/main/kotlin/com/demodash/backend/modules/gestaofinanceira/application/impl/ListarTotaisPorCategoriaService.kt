package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.ListarTotaisPorCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarTotaisPorCategoriaService(
    private val transacaoRepository: TransacaoRepository,
) : ListarTotaisPorCategoriaUseCase {
    override fun execute(
        command: ListarTotaisPorCategoriaUseCase.ListarTotaisPorCategoriaCommand,
    ): List<TotalPorCategoria> =
        transacaoRepository.somarPorCategoria(
            tipo = command.tipo,
            inicio = command.mes.atDay(1),
            fim = command.mes.atEndOfMonth(),
        )
}
