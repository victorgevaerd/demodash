package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.port.EditarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class EditarTransacaoService(
    private val transacaoRepository: TransacaoRepository,
    private val clock: Clock,
) : EditarTransacaoUseCase {
    override fun execute(command: EditarTransacaoUseCase.EditarTransacaoCommand): Transacao {
        val transacao =
            transacaoRepository.buscarPorId(command.id)
                ?: throw ResourceNotFoundException("Transação", command.id)

        val atualizada =
            transacao.copy(
                categoria = command.categoria ?: transacao.categoria,
                valor = command.valor ?: transacao.valor,
                descricao = command.descricao ?: transacao.descricao,
                data = command.data ?: transacao.data,
                comprovanteUrl = command.comprovanteUrl ?: transacao.comprovanteUrl,
                updatedAt = clock.instant(),
            )

        return transacaoRepository.atualizar(atualizada)
    }
}
