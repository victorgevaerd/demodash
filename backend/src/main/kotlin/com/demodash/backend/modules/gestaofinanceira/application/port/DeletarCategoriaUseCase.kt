package com.demodash.backend.modules.gestaofinanceira.application.port

import java.util.UUID

fun interface DeletarCategoriaUseCase {
    fun execute(id: UUID)
}
