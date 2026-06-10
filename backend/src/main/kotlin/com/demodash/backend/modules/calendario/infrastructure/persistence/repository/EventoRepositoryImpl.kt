package com.demodash.backend.modules.calendario.infrastructure.persistence.repository

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoFiltros
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.calendario.infrastructure.persistence.entity.EventoEntity
import com.demodash.backend.modules.calendario.infrastructure.persistence.mapper.EventoPersistenceMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@Repository("eventoRepositoryImpl")
class EventoRepositoryImpl(
    private val jpaRepository: EventoJpaRepository,
    private val mapper: EventoPersistenceMapper,
) : EventoRepository {
    override fun salvar(evento: Evento): Evento = mapper.toDomain(jpaRepository.save(mapper.toEntity(evento)))

    override fun buscarPorId(id: UUID): Evento? = jpaRepository.findById(id).map(mapper::toDomain).orElse(null)

    override fun buscarPorIds(ids: Collection<UUID>): List<Evento> =
        jpaRepository.findAllById(ids).map(mapper::toDomain)

    override fun listar(
        filtros: EventoFiltros,
        pageable: Pageable,
    ): Page<Evento> {
        val spec = buildSpec(filtros)
        return jpaRepository.findAll(spec, pageable).map(mapper::toDomain)
    }

    override fun atualizar(evento: Evento): Evento = mapper.toDomain(jpaRepository.save(mapper.toEntity(evento)))

    override fun deletar(id: UUID) = jpaRepository.deleteById(id)

    // Filtra por DATA_INICIO (não por sobreposição com DATA_FIM): retorna eventos cujo início
    // cai no intervalo. Suficiente para o calendário mensal do capítulo, cujos eventos são
    // pontuais ou de curta duração. Se eventos multi-dia forem introduzidos futuramente,
    // substituir por: DATA_INICIO < ate+1 AND (DATA_FIM IS NULL OR DATA_FIM >= de).
    private fun buildSpec(filtros: EventoFiltros): Specification<EventoEntity> {
        val inicioRange: Instant? = filtros.de?.atStartOfDay(ZoneOffset.UTC)?.toInstant()
        val fimRange: Instant? =
            filtros.ate
                ?.plusDays(1)
                ?.atStartOfDay(ZoneOffset.UTC)
                ?.toInstant()
        val tipo: TipoEvento? = filtros.tipo

        return Specification
            .where<EventoEntity>(
                // Semântica de sobreposição (overlap): o evento sobrepõe o intervalo se
                // coalesce(dataFim, dataInicio) >= inicioRange  (o evento termina depois do início do intervalo)
                // E dataInicio < fimRange                       (o evento começa antes do fim do intervalo)
                // Isso captura também eventos que começam antes do mês visível e terminam dentro dele.
                inicioRange?.let { inicio ->
                    Specification { root, _, cb ->
                        val dataFim = root.get<Instant>("dataFim")
                        val dataInicio = root.get<Instant>("dataInicio")
                        val efetivamenteAteFim = cb.coalesce(dataFim, dataInicio)
                        cb.greaterThanOrEqualTo(efetivamenteAteFim, inicio)
                    }
                },
            ).and(
                fimRange?.let { fim ->
                    Specification { root, _, cb ->
                        cb.lessThan(root.get("dataInicio"), fim)
                    }
                },
            ).and(
                tipo?.let { t ->
                    Specification { root, _, cb ->
                        cb.equal(root.get<TipoEvento>("tipo"), t)
                    }
                },
            )
    }
}
