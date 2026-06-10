package com.demodash.backend.modules.frequencia.application.impl

import com.demodash.backend.modules.frequencia.application.port.ListarFrequenciaMembrosUseCase
import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarFrequenciaMembrosService(
    private val registroPresencaRepository: RegistroPresencaRepository,
) : ListarFrequenciaMembrosUseCase {
    override fun execute(pageable: Pageable): Page<ResumoFrequenciaMembro> =
        registroPresencaRepository.listarResumoPorMembro(pageable)
}
