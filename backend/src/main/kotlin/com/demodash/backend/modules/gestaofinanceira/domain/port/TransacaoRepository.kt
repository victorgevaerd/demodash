package com.demodash.backend.modules.gestaofinanceira.domain.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoMensalBruto
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class TransacaoFiltros(
    val tipo: TipoTransacao? = null,
    val categorias: List<CategoriaTransacao>? = null,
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

    fun somar(
        tipo: TipoTransacao,
        inicio: LocalDate?,
        fim: LocalDate?,
    ): BigDecimal

    fun somarPorCategoria(
        tipo: TipoTransacao,
        inicio: LocalDate?,
        fim: LocalDate?,
    ): List<TotalPorCategoria>

    fun somarPorDia(
        tipo: TipoTransacao,
        inicio: LocalDate,
        fim: LocalDate,
    ): List<PontoSerie>

    fun somarPorMes(
        tipo: TipoTransacao,
        inicio: LocalDate,
        fim: LocalDate,
    ): List<PontoMensalBruto>
}
