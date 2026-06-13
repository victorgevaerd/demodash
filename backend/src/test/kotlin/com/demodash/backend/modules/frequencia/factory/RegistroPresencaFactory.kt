package com.demodash.backend.modules.frequencia.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import org.springframework.stereotype.Component
import java.time.Clock
import java.util.UUID
import java.util.function.Consumer

@Component
class RegistroPresencaFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val registroPresencaRepository: RegistroPresencaRepository,
    private val clock: Clock,
) : DataFactory<RegistroPresenca, RegistroPresencaFactory.Spec>(
        creationStrategy,
        { registros -> registroPresencaRepository.salvarTodos(listOf(registros)).first() },
    ) {
    override fun build(spec: Spec): RegistroPresenca =
        RegistroPresenca.create(
            eventoId = spec.eventoId.get(),
            membroId = spec.membroId.get(),
            presente = spec.presente.get(),
            registradoPorId = spec.registradoPorId.get(),
            clock = clock,
        )

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.eventoId.setDefault { UUID.randomUUID() }
        spec.membroId.setDefault { UUID.randomUUID() }
        spec.presente.setDefault { true }
        spec.registradoPorId.setDefault { UUID.randomUUID() }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> = Consumer { } // uniqueness via (eventoId, membroId) — caller must ensure distinct pairs

    class Spec {
        val eventoId = SpecValue<UUID>()
        val membroId = SpecValue<UUID>()
        val presente = SpecValue<Boolean>()
        val registradoPorId = SpecValue<UUID>()
    }
}
