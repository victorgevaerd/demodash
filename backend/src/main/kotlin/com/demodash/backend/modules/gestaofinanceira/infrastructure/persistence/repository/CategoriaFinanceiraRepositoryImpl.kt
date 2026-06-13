package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.mapper.CategoriaFinanceiraPersistenceMapper
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository("categoriaFinanceiraRepositoryImpl")
class CategoriaFinanceiraRepositoryImpl(
    private val jpaRepository: CategoriaFinanceiraJpaRepository,
    private val transacaoJpaRepository: TransacaoJpaRepository,
    private val mapper: CategoriaFinanceiraPersistenceMapper,
) : CategoriaFinanceiraRepository {
    override fun save(categoria: CategoriaFinanceira): CategoriaFinanceira =
        mapper.toDomain(jpaRepository.save(mapper.toEntity(categoria)))

    override fun update(categoria: CategoriaFinanceira): CategoriaFinanceira =
        mapper.toDomain(jpaRepository.save(mapper.toEntity(categoria)))

    override fun findById(id: UUID): CategoriaFinanceira? =
        jpaRepository
            .findById(id)
            .map(mapper::toDomain)
            .orElse(null)

    override fun findAll(tipo: TipoTransacao?): List<CategoriaFinanceira> =
        (tipo?.let { jpaRepository.findAllByTipoOrderByNomeAsc(it) } ?: jpaRepository.findAllByOrderByNomeAsc())
            .map(mapper::toDomain)

    override fun existsByNomeIgnoreCaseAndTipo(
        nome: String,
        tipo: TipoTransacao,
    ): Boolean = jpaRepository.existsByNomeIgnoreCaseAndTipo(nome, tipo)

    override fun existsByNomeIgnoreCaseAndTipoAndIdNot(
        nome: String,
        tipo: TipoTransacao,
        excludeId: UUID,
    ): Boolean = jpaRepository.existsByNomeIgnoreCaseAndTipoAndIdNot(nome, tipo, excludeId)

    override fun existsTransacoesVinculadas(id: UUID): Boolean = transacaoJpaRepository.countByCategoriaId(id) > 0

    /**
     * `flush()` força o DELETE a executar de forma síncrona, ainda dentro da transação do caso
     * de uso. Sem ele, o SQL só seria enviado no commit (após o método retornar) e uma eventual
     * violação de FK (transação vinculada inserida em uma corrida com o pré-check) estouraria
     * fora do try/catch do DeletarCategoriaService, virando 500 em vez do 409 esperado.
     */
    override fun deleteById(id: UUID) {
        jpaRepository.deleteById(id)
        jpaRepository.flush()
    }
}
