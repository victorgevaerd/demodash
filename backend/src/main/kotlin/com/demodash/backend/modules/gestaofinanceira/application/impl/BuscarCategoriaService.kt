package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.port.BuscarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class BuscarCategoriaService(
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
) : BuscarCategoriaUseCase {
    override fun execute(id: UUID): CategoriaFinanceira =
        categoriaFinanceiraRepository.findById(id)
            ?: throw ResourceNotFoundException("Categoria", id)
}
