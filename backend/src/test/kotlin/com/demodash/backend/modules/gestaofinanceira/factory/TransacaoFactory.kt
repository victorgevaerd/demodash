package com.demodash.backend.modules.gestaofinanceira.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import java.util.function.Consumer

@Component
class TransacaoFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val transacaoRepository: TransacaoRepository,
    private val clock: Clock,
) : DataFactory<Transacao, TransacaoFactory.Spec>(creationStrategy, transacaoRepository::salvar) {
    override fun build(spec: Spec): Transacao =
        Transacao.create(
            tipo = spec.tipo.get(),
            categoria = spec.categoria.get(),
            valor = spec.valor.get(),
            descricao = spec.descricao.get(),
            data = spec.data.get(),
            comprovanteUrl = spec.comprovanteUrl.get(),
            gestaoId = spec.gestaoId.get(),
            registradoPorId = spec.registradoPorId.get(),
            clock = clock,
        )

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.tipo.setDefault { TipoTransacao.ENTRADA }
        spec.categoria.setDefault { CategoriaTransacao.MENSALIDADE }
        spec.valor.setDefault { BigDecimal("100.00") }
        spec.descricao.setDefault { "Transação ${faker.lorem().characters(8)}" }
        spec.data.setDefault { LocalDate.now() }
        spec.comprovanteUrl.setDefault { null }
        spec.gestaoId.setDefault { null }
        spec.registradoPorId.setDefault { UUID.randomUUID() }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> = Consumer { it.descricao.set("${spec.descricao.get()}_$index") }

    class Spec {
        val tipo = SpecValue<TipoTransacao>()
        val categoria = SpecValue<CategoriaTransacao>()
        val valor = SpecValue<BigDecimal>()
        val descricao = SpecValue<String>()
        val data = SpecValue<LocalDate>()
        val comprovanteUrl = SpecValue<String?>()
        val gestaoId = SpecValue<UUID?>()
        val registradoPorId = SpecValue<UUID>()
    }
}
