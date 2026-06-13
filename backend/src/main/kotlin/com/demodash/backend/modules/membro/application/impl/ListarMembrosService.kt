package com.demodash.backend.modules.membro.application.impl

import com.demodash.backend.modules.membro.application.port.ListarMembrosUseCase
import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ListarMembrosService(
    private val membroRepository: MembroRepository,
) : ListarMembrosUseCase {
    override fun execute(): List<Membro> = membroRepository.listarTodos()
}
