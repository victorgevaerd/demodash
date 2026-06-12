package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.calendario.application.port.CriarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class CriarEventoService(
    private val eventoRepository: EventoRepository,
    private val membroRepository: MembroRepository,
    private val clock: Clock,
) : CriarEventoUseCase {
    override fun execute(command: CriarEventoUseCase.CriarEventoCommand): Evento {
        validarParticipantes(command.participantesIds)

        val evento =
            Evento.create(
                titulo = command.titulo,
                descricao = command.descricao,
                tipo = command.tipo,
                dataInicio = command.dataInicio,
                dataFim = command.dataFim,
                diaInteiro = command.diaInteiro,
                local = command.local,
                gestaoId = command.gestaoId,
                criadoPorId = command.criadoPorId,
                participantesIds = command.participantesIds,
                criadoPorMembroId = command.criadoPorMembroId,
                clock = clock,
            )

        return eventoRepository.salvar(evento)
    }

    private fun validarParticipantes(ids: Set<java.util.UUID>) {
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
