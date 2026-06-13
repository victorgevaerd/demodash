package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao

fun interface CriarCategoriaUseCase {
    fun execute(command: CriarCategoriaCommand): CategoriaFinanceira

    data class CriarCategoriaCommand(
        val nome: String,
        val tipo: TipoTransacao,
        val descricao: String?,
    )
}
