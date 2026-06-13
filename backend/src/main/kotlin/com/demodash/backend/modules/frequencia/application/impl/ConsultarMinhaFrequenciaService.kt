package com.demodash.backend.modules.frequencia.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.frequencia.application.port.ConsultarFrequenciaMembroUseCase
import com.demodash.backend.modules.frequencia.application.port.ConsultarMinhaFrequenciaUseCase
import com.demodash.backend.modules.frequencia.domain.model.HistoricoFrequenciaMembro
import com.demodash.backend.modules.frequencia.domain.model.ItemHistoricoFrequencia
import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class ConsultarMinhaFrequenciaService(
    private val registroPresencaRepository: RegistroPresencaRepository,
    private val membroRepository: MembroRepository,
    private val eventoRepository: EventoRepository,
) : ConsultarMinhaFrequenciaUseCase,
    ConsultarFrequenciaMembroUseCase {
    override fun execute(membroId: UUID): HistoricoFrequenciaMembro {
        val membro =
            membroRepository.findById(membroId)
                ?: throw ResourceNotFoundException("Membro", membroId)

        val registros = registroPresencaRepository.buscarPorMembro(membroId)
        val totalRegistros = registros.size.toLong()
        val totalPresencas = registros.count { it.presente }.toLong()
        val percentual = ResumoFrequenciaMembro.calcularPercentual(totalPresencas, totalRegistros)

        val eventoIds = registros.map { it.eventoId }
        val eventosPorId = eventoRepository.buscarPorIds(eventoIds).associateBy { it.id }

        val historico =
            registros
                .mapNotNull { registro ->
                    val evento = eventosPorId[registro.eventoId] ?: return@mapNotNull null
                    ItemHistoricoFrequencia(
                        eventoId = evento.id,
                        eventoTitulo = evento.titulo,
                        eventoDataInicio = evento.dataInicio,
                        presente = registro.presente,
                    )
                }.sortedByDescending { it.eventoDataInicio }

        return HistoricoFrequenciaMembro(
            membroId = membro.id,
            membroNome = membro.nome,
            totalRegistros = totalRegistros,
            totalPresencas = totalPresencas,
            percentual = percentual,
            historico = historico,
        )
    }
}
