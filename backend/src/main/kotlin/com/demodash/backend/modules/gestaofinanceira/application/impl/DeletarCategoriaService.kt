package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.port.DeletarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class DeletarCategoriaService(
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
) : DeletarCategoriaUseCase {
    override fun execute(id: UUID) {
        val categoria =
            categoriaFinanceiraRepository.findById(id)
                ?: throw ResourceNotFoundException("Categoria", id)

        if (categoriaFinanceiraRepository.existsTransacoesVinculadas(id)) {
            throw ConflictException(
                message =
                    "A categoria '${categoria.nome}' está vinculada a uma ou mais transações e não pode ser excluída.",
                userAction = "Reatribua as transações vinculadas a outra categoria antes de excluí-la.",
            )
        }

        try {
            categoriaFinanceiraRepository.deleteById(id)
        } catch (ex: DataIntegrityViolationException) {
            throw ConflictException(
                message =
                    "A categoria '${categoria.nome}' foi vinculada a uma transação durante a operação e não pode ser excluída.",
                userAction = "Tente novamente após reatribuir a transação vinculada.",
            )
        }
    }
}
