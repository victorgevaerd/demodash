package com.demodash.backend.modules.gestaofinanceira.domain.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import java.util.UUID

interface CategoriaFinanceiraRepository {
    fun save(categoria: CategoriaFinanceira): CategoriaFinanceira

    fun update(categoria: CategoriaFinanceira): CategoriaFinanceira

    fun findById(id: UUID): CategoriaFinanceira?

    fun findAll(tipo: TipoTransacao?): List<CategoriaFinanceira>

    fun existsByNomeIgnoreCaseAndTipo(
        nome: String,
        tipo: TipoTransacao,
    ): Boolean

    fun existsByNomeIgnoreCaseAndTipoAndIdNot(
        nome: String,
        tipo: TipoTransacao,
        excludeId: UUID,
    ): Boolean

    /** Indica se há transações vinculadas a esta categoria (impede exclusão). */
    fun existsTransacoesVinculadas(id: UUID): Boolean

    fun deleteById(id: UUID)
}
