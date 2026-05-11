package com.demodash.backend.modules.membro.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.LocalDate
import java.util.function.Consumer

@Component
class MembroFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val membroRepository: MembroRepository,
    private val clock: Clock,
) : DataFactory<Membro, MembroFactory.Spec>(creationStrategy, membroRepository::save) {
    override fun build(spec: Spec): Membro =
        Membro.create(
            email = spec.email.get(),
            nome = spec.nome.get(),
            idDeMolay = spec.idDeMolay.get(),
            dataNascimento = spec.dataNascimento.get(),
            dataIniciacao = spec.dataIniciacao.get(),
            dataElevacao = spec.dataElevacao.get(),
            clock = clock,
        )

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.nome.setDefault { faker.name().fullName() }
        spec.email.setDefault { faker.internet().emailAddress("membro.${faker.numerify("######")}") }
        spec.idDeMolay.setDefault { faker.numerify("##########") }
        spec.dataNascimento.setDefault { LocalDate.now(clock).minusYears(18) }
        spec.dataIniciacao.setDefault { LocalDate.now(clock).minusYears(2) }
        spec.dataElevacao.setDefault { null }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> =
        Consumer {
            it.email.set(
                spec.email.get().let { email ->
                    val parts = email.split("@")
                    "${parts[0]}$index@${parts[1]}"
                },
            )
            it.idDeMolay.set("${spec.idDeMolay.get()}$index")
        }

    class Spec {
        val nome = SpecValue<String>()
        val email = SpecValue<String>()
        val idDeMolay = SpecValue<String>()
        val dataNascimento = SpecValue<LocalDate?>()
        val dataIniciacao = SpecValue<LocalDate?>()
        val dataElevacao = SpecValue<LocalDate?>()
    }
}
