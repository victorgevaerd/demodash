package com.demodash.backend.modules.gestaofinanceira.domain.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate
import java.util.UUID

data class TransacaoFiltros(
    val tipo: TipoTransacao? = null,
    val categoria: CategoriaTransacao? = null,
    val dataInicio: LocalDate? = null,
    val dataFim: LocalDate? = null,
)

interface TransacaoRepository {
    fun salvar(transacao: Transacao): Transacao

    fun buscarPorId(id: UUID): Transacao?

    fun listar(
        filtros: TransacaoFiltros,
        pageable: Pageable,
    ): Page<Transacao>

    fun atualizar(transacao: Transacao): Transacao

    fun deletar(id: UUID)
}
