package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import java.util.UUID

fun interface EditarCategoriaUseCase {
    fun execute(
        id: UUID,
        command: EditarCategoriaCommand,
    ): CategoriaFinanceira

    data class EditarCategoriaCommand(
        val nome: String,
        val descricao: String?,
    )
}
