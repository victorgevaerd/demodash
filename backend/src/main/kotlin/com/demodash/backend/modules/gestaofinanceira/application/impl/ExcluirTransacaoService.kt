package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.port.ExcluirTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ExcluirTransacaoService(
    private val transacaoRepository: TransacaoRepository,
) : ExcluirTransacaoUseCase {
    override fun execute(id: UUID) {
        transacaoRepository.buscarPorId(id) ?: throw ResourceNotFoundException("Transação", id)
        transacaoRepository.deletar(id)
    }
}
