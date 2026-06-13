package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoMensalBruto
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoFiltros
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.mapper.TransacaoPersistenceMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Repository("transacaoRepositoryImpl")
class TransacaoRepositoryImpl(
    private val jpaRepository: TransacaoJpaRepository,
    private val categoriaFinanceiraJpaRepository: CategoriaFinanceiraJpaRepository,
    private val mapper: TransacaoPersistenceMapper,
) : TransacaoRepository {
    private fun persist(transacao: Transacao): Transacao {
        val categoriaRef = categoriaFinanceiraJpaRepository.getReferenceById(transacao.categoria.id)
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(transacao, categoriaRef)))
    }

    override fun salvar(transacao: Transacao): Transacao = persist(transacao)

    override fun buscarPorId(id: UUID): Transacao? = jpaRepository.findByIdWithCategoria(id)?.let(mapper::toDomain)

    override fun listar(
        filtros: TransacaoFiltros,
        pageable: Pageable,
    ): Page<Transacao> =
        jpaRepository
            .findAllWithFilters(
                tipo = filtros.tipo,
                categorias = filtros.categorias,
                dataInicio = filtros.dataInicio,
                dataFim = filtros.dataFim,
                pageable = pageable,
            ).map(mapper::toDomain)

    override fun atualizar(transacao: Transacao): Transacao = persist(transacao)

    override fun deletar(id: UUID) = jpaRepository.deleteById(id)

    override fun somar(
        tipo: TipoTransacao,
        inicio: LocalDate?,
        fim: LocalDate?,
    ): BigDecimal = jpaRepository.somar(tipo, inicio, fim)

    override fun somarPorCategoria(
        tipo: TipoTransacao,
        inicio: LocalDate?,
        fim: LocalDate?,
    ): List<TotalPorCategoria> = jpaRepository.somarPorCategoria(tipo, inicio, fim)

    override fun somarPorDia(
        tipo: TipoTransacao,
        inicio: LocalDate,
        fim: LocalDate,
    ): List<PontoSerie> = jpaRepository.somarPorDia(tipo, inicio, fim)

    override fun somarPorMes(
        tipo: TipoTransacao,
        inicio: LocalDate,
        fim: LocalDate,
    ): List<PontoMensalBruto> = jpaRepository.somarPorMes(tipo, inicio, fim)
}
