package com.demodash.backend.modules.frequencia.application.port

import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

fun interface ListarFrequenciaMembrosUseCase {
    /** Retorna resumo paginado de frequência de todos os membros (gated FREQUENCIA:LER_TODOS). */
    fun execute(pageable: Pageable): Page<ResumoFrequenciaMembro>
}
