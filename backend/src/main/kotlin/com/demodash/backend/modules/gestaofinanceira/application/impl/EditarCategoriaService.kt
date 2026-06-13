package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.port.EditarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.exception.CategoriaNomeDuplicadoException
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class EditarCategoriaService(
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
    private val clock: Clock,
) : EditarCategoriaUseCase {
    override fun execute(
        id: UUID,
        command: EditarCategoriaUseCase.EditarCategoriaCommand,
    ): CategoriaFinanceira {
        val categoria =
            categoriaFinanceiraRepository.findById(id)
                ?: throw ResourceNotFoundException("Categoria", id)

        val nomeNormalizado = command.nome.trim().replace(Regex("\\s+"), " ")

        if (categoriaFinanceiraRepository.existsByNomeIgnoreCaseAndTipoAndIdNot(nomeNormalizado, categoria.tipo, id)) {
            throw CategoriaNomeDuplicadoException(nomeNormalizado, categoria.tipo)
        }

        val atualizada =
            categoria.copy(
                nome = nomeNormalizado,
                descricao = command.descricao,
                updatedAt = Instant.now(clock),
            )

        return categoriaFinanceiraRepository.update(atualizada)
    }
}
