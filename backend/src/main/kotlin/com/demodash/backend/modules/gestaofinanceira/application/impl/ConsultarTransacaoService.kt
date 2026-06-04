package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class ConsultarTransacaoService(
    private val transacaoRepository: TransacaoRepository,
) : ConsultarTransacaoUseCase {
    override fun execute(id: UUID): Transacao =
        transacaoRepository.buscarPorId(id)
            ?: throw ResourceNotFoundException("Transação", id)
}
