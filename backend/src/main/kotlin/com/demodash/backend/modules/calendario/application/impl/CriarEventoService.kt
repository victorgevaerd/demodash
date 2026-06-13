package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.modules.calendario.application.port.CriarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class CriarEventoService(
    private val eventoRepository: EventoRepository,
    private val validarParticipantes: ValidarParticipantesService,
    private val clock: Clock,
) : CriarEventoUseCase {
    override fun execute(command: CriarEventoUseCase.CriarEventoCommand): Evento {
        validarParticipantes.validar(command.participantesIds)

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
}
