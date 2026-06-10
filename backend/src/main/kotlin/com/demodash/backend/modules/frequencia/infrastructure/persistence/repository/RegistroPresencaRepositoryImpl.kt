package com.demodash.backend.modules.frequencia.infrastructure.persistence.repository

import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import com.demodash.backend.modules.frequencia.infrastructure.persistence.mapper.RegistroPresencaPersistenceMapper
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository("registroPresencaRepositoryImpl")
class RegistroPresencaRepositoryImpl(
    private val jpaRepository: RegistroPresencaJpaRepository,
    private val mapper: RegistroPresencaPersistenceMapper,
    private val membroRepository: MembroRepository,
) : RegistroPresencaRepository {
    override fun salvarTodos(registros: List<RegistroPresenca>): List<RegistroPresenca> =
        jpaRepository
            .saveAll(registros.map(mapper::toEntity))
            .map(mapper::toDomain)

    override fun buscarPorEvento(eventoId: UUID): List<RegistroPresenca> =
        jpaRepository.findByEventoId(eventoId).map(mapper::toDomain)

    override fun buscarPorMembro(membroId: UUID): List<RegistroPresenca> =
        jpaRepository.findByMembroId(membroId).map(mapper::toDomain)

    override fun listarResumoPorMembro(pageable: Pageable): Page<ResumoFrequenciaMembro> {
        val page = jpaRepository.agregarFrequenciaPorMembro(pageable)
        val membrosPorId = membroRepository.findAllByIds(page.content.map { it.membroId }).associateBy { it.id }
        return page.map { agregado ->
            val membro = membrosPorId[agregado.membroId]
            ResumoFrequenciaMembro(
                membroId = agregado.membroId,
                membroNome = membro?.nome ?: "Membro não encontrado",
                totalRegistros = agregado.totalRegistros,
                totalPresencas = agregado.totalPresencas,
                percentual =
                    ResumoFrequenciaMembro.calcularPercentual(
                        agregado.totalPresencas,
                        agregado.totalRegistros,
                    ),
            )
        }
    }

}
