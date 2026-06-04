package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoFiltros
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.mapper.TransacaoPersistenceMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository("transacaoRepositoryImpl")
@Transactional
class TransacaoRepositoryImpl(
    private val jpaRepository: TransacaoJpaRepository,
    private val mapper: TransacaoPersistenceMapper,
) : TransacaoRepository {
    override fun salvar(transacao: Transacao): Transacao =
        mapper.toDomain(jpaRepository.save(mapper.toEntity(transacao)))

    override fun buscarPorId(id: UUID): Transacao? = jpaRepository.findById(id).map(mapper::toDomain).orElse(null)

    override fun listar(
        filtros: TransacaoFiltros,
        pageable: Pageable,
    ): Page<Transacao> =
        jpaRepository
            .findAllWithFilters(
                tipo = filtros.tipo,
                categoria = filtros.categoria,
                dataInicio = filtros.dataInicio,
                dataFim = filtros.dataFim,
                pageable = pageable,
            ).map(mapper::toDomain)

    override fun atualizar(transacao: Transacao): Transacao =
        mapper.toDomain(jpaRepository.save(mapper.toEntity(transacao)))

    override fun deletar(id: UUID) = jpaRepository.deleteById(id)
}
