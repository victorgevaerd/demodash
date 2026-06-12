package com.demodash.backend.modules.calendario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.calendario.application.port.EditarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Service
@Transactional
class EditarEventoService(
    private val eventoRepository: EventoRepository,
    private val membroRepository: MembroRepository,
    private val usuarioRepository: UsuarioRepository,
    private val clock: Clock,
) : EditarEventoUseCase {
    override fun execute(command: EditarEventoUseCase.EditarEventoCommand): Evento {
        val evento =
            eventoRepository.buscarPorId(command.id)
                ?: throw ResourceNotFoundException("Evento", command.id)

        validarParticipantes(command.participantesIds)

        // Re-inclui o criador original como participante — invariante autoritativa.
        val criadorMembroId = usuarioRepository.findOneById(evento.criadoPorId).membroId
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

    private fun validarParticipantes(ids: Set<UUID>) {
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
