package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoFiltros
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

fun interface ListarTransacoesUseCase {
    fun execute(command: ListarTransacoesCommand): Page<Transacao>

    data class ListarTransacoesCommand(
        val filtros: TransacaoFiltros,
        val pageable: Pageable,
    )
}
