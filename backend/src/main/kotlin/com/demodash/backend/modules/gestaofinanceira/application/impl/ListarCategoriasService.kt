package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.ListarCategoriasUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarCategoriasService(
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
) : ListarCategoriasUseCase {
    override fun execute(tipo: TipoTransacao?): List<CategoriaFinanceira> = categoriaFinanceiraRepository.findAll(tipo)
}
