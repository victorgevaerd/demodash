package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.modules.gestaofinanceira.application.port.CriarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.exception.CategoriaNomeDuplicadoException
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class CriarCategoriaService(
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
    private val clock: Clock,
) : CriarCategoriaUseCase {
    override fun execute(command: CriarCategoriaUseCase.CriarCategoriaCommand): CategoriaFinanceira {
        val nomeNormalizado = command.nome.trim().replace(Regex("\\s+"), " ")

        if (categoriaFinanceiraRepository.existsByNomeIgnoreCaseAndTipo(nomeNormalizado, command.tipo)) {
            throw CategoriaNomeDuplicadoException(nomeNormalizado, command.tipo)
        }

        val categoria =
            CategoriaFinanceira.create(
                nome = nomeNormalizado,
                tipo = command.tipo,
                descricao = command.descricao,
                clock = clock,
            )

        return categoriaFinanceiraRepository.save(categoria)
    }
}
