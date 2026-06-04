package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

fun interface EditarTransacaoUseCase {
    fun execute(command: EditarTransacaoCommand): Transacao

    data class EditarTransacaoCommand(
        val id: UUID,
        val categoria: CategoriaTransacao?,
        val valor: BigDecimal?,
        val descricao: String?,
        val data: LocalDate?,
        val comprovanteUrl: String?,
    )
}
