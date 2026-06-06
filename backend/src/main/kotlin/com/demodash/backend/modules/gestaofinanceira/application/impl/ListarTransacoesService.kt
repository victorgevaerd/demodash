package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.ListarTransacoesUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.data.domain.Page
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarTransacoesService(
    private val transacaoRepository: TransacaoRepository,
) : ListarTransacoesUseCase {
    override fun execute(command: ListarTransacoesUseCase.ListarTransacoesCommand): Page<Transacao> =
        transacaoRepository.listar(command.filtros, command.pageable)
}
