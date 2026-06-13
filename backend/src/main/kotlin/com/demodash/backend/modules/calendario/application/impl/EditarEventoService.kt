package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.application.port.EditarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class EditarEventoService(
    private val eventoRepository: EventoRepository,
    private val validarParticipantes: ValidarParticipantesService,
    private val usuarioRepository: UsuarioRepository,
    private val clock: Clock,
) : EditarEventoUseCase {
    override fun execute(command: EditarEventoUseCase.EditarEventoCommand): Evento {
        val evento =
            eventoRepository.buscarPorId(command.id)
                ?: throw ResourceNotFoundException("Evento", command.id)

        validarParticipantes.validar(command.participantesIds)

        // Re-inclui o criador original se ainda existir — invariante autoritativa.
        // Criador deletado não bloqueia edições de eventos históricos.
        val criadorMembroId = usuarioRepository.findById(evento.criadoPorId)?.membroId
        val participantesFinal = command.participantesIds + setOfNotNull(criadorMembroId)

        val atualizado =
            evento.copy(
                titulo = command.titulo,
                descricao = command.descricao,
                tipo = command.tipo,
                dataInicio = command.dataInicio,
                dataFim = command.dataFim,
                diaInteiro = command.diaInteiro,
                local = command.local,
                gestaoId = command.gestaoId,
                participantesIds = participantesFinal,
                updatedAt = clock.instant(),
            )

        return eventoRepository.atualizar(atualizado)
    }
}
