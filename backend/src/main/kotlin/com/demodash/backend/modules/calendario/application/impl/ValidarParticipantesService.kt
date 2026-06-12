package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class ValidarParticipantesService(
    private val membroRepository: MembroRepository,
) {
    fun validar(ids: Set<UUID>) {
        if (ids.isEmpty()) return
        val encontrados = membroRepository.findAllByIds(ids).map { it.id }.toSet()
        val inexistentes = ids - encontrados
        if (inexistentes.isNotEmpty()) {
            throw ValidacaoException(
                message = "Um ou mais participantes não foram encontrados.",
                userAction = "Verifique os membros selecionados e tente novamente.",
                details = mapOf("participantesIds" to "IDs inexistentes: $inexistentes"),
            )
        }
    }
}
