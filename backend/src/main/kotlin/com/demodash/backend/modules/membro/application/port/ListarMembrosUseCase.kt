package com.demodash.backend.modules.membro.application.port

import com.demodash.backend.modules.membro.domain.model.Membro

fun interface ListarMembrosUseCase {
    fun execute(): List<Membro>
}
