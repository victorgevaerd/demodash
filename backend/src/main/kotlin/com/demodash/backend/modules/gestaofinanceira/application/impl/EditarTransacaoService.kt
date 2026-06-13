package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.gestaofinanceira.application.port.EditarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class EditarTransacaoService(
    private val transacaoRepository: TransacaoRepository,
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
    private val clock: Clock,
) : EditarTransacaoUseCase {
    override fun execute(command: EditarTransacaoUseCase.EditarTransacaoCommand): Transacao {
        val transacao =
            transacaoRepository.buscarPorId(command.id)
                ?: throw ResourceNotFoundException("Transação", command.id)

        val categoria =
            if (command.categoriaId != null) {
                val categoriaEncontrada =
                    categoriaFinanceiraRepository.findById(command.categoriaId)
                        ?: throw ResourceNotFoundException("Categoria", command.categoriaId)

                if (categoriaEncontrada.tipo != transacao.tipo) {
                    throw ValidacaoException(
                        message =
                            "A categoria '${categoriaEncontrada.nome}' não pertence ao tipo '${transacao.tipo.name}'.",
                        details = mapOf("categoriaId" to "Categoria incompatível com o tipo da transação."),
                    )
                }

                categoriaEncontrada
            } else {
                transacao.categoria
            }

        val atualizada =
            transacao.copy(
                categoria = categoria,
                valor = command.valor ?: transacao.valor,
                descricao = command.descricao ?: transacao.descricao,
                data = command.data ?: transacao.data,
                comprovanteUrl = command.comprovanteUrl ?: transacao.comprovanteUrl,
                updatedAt = clock.instant(),
            )

        return transacaoRepository.atualizar(atualizada)
    }
}
