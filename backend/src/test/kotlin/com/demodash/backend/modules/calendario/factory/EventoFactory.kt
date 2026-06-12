package com.demodash.backend.modules.calendario.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Instant
import java.util.UUID
import java.util.function.Consumer

@Component
class EventoFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val eventoRepository: EventoRepository,
    private val clock: Clock,
) : DataFactory<Evento, EventoFactory.Spec>(creationStrategy, eventoRepository::salvar) {
    override fun build(spec: Spec): Evento =
        Evento.create(
            titulo = spec.titulo.get(),
            descricao = spec.descricao.get(),
            tipo = spec.tipo.get(),
            dataInicio = spec.dataInicio.get(),
            dataFim = spec.dataFim.get(),
            diaInteiro = spec.diaInteiro.get(),
            local = spec.local.get(),
            gestaoId = spec.gestaoId.get(),
            criadoPorId = spec.criadoPorId.get(),
            participantesIds = spec.participantesIds.get(),
            criadoPorMembroId = spec.criadoPorMembroId.get(),
            clock = clock,
        )

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.titulo.setDefault { "Evento ${faker.lorem().characters(8)}" }
        spec.descricao.setDefault { null }
        spec.tipo.setDefault { TipoEvento.SESSAO }
        spec.dataInicio.setDefault { clock.instant() }
        spec.dataFim.setDefault { null }
        spec.diaInteiro.setDefault { false }
        spec.local.setDefault { null }
        spec.gestaoId.setDefault { null }
        spec.criadoPorId.setDefault { UUID.randomUUID() }
        spec.participantesIds.setDefault { emptySet() }
        spec.criadoPorMembroId.setDefault { null }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> = Consumer { it.titulo.set("${spec.titulo.get()}_$index") }

    class Spec {
        val titulo = SpecValue<String>()
        val descricao = SpecValue<String?>()
        val tipo = SpecValue<TipoEvento>()
        val dataInicio = SpecValue<Instant>()
        val dataFim = SpecValue<Instant?>()
        val diaInteiro = SpecValue<Boolean>()
        val local = SpecValue<String?>()
        val gestaoId = SpecValue<UUID?>()
        val criadoPorId = SpecValue<UUID>()
        val participantesIds = SpecValue<Set<UUID>>()
        val criadoPorMembroId = SpecValue<UUID?>()
    }
}
