package com.demodash.backend.modules.gestaofinanceira.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.springframework.stereotype.Component
import java.time.Clock
import java.util.function.Consumer

@Component
class CategoriaFinanceiraFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
    private val clock: Clock,
) : DataFactory<CategoriaFinanceira, CategoriaFinanceiraFactory.Spec>(
        creationStrategy,
        categoriaFinanceiraRepository::save,
    ) {
    override fun build(spec: Spec): CategoriaFinanceira =
        CategoriaFinanceira.create(
            nome = spec.nome.get(),
            tipo = spec.tipo.get(),
            descricao = spec.descricao.get(),
            clock = clock,
        )

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.nome.setDefault { "Categoria ${faker.lorem().characters(8)}" }
        spec.tipo.setDefault { TipoTransacao.ENTRADA }
        spec.descricao.setDefault { null }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> = Consumer { it.nome.set("${spec.nome.get()}_$index") }

    class Spec {
        val nome = SpecValue<String>()
        val tipo = SpecValue<TipoTransacao>()
        val descricao = SpecValue<String?>()
    }
}
