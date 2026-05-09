package com.demodash.backend.common.factory

import com.github.javafaker.Faker
import java.util.Locale
import java.util.function.Consumer

abstract class DataFactory<T, S>(
    protected val creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val persister: (T) -> T = { it },
) {
    protected val faker: Faker = Faker(Locale.of("pt", "BR"))

    protected abstract fun build(spec: S): T

    protected abstract fun defaultSpec(): S

    protected abstract fun uniquifySpec(
        spec: S,
        index: Int,
    ): Consumer<S>

    private fun persist(spec: S): T = persister(build(spec))

    fun create(specApplier: Consumer<S> = Consumer(function = {})): T {
        val fullSpec = createSpec(specApplier)
        return persist(fullSpec)
    }

    fun create(
        specApplier: Consumer<S> = Consumer(function = {}),
        quantity: Int = 1,
    ): List<T> {
        require(quantity >= 1) { "Quantity must be at least 1." }
        return (1..quantity).map { index ->
            val fullSpec = createSpec(specApplier, index)
            return@map if (creationStrategy.isPersistent()) {
                persist(fullSpec)
            } else {
                build(fullSpec)
            }
        }
    }

    private fun createSpec(
        specApplier: Consumer<S>,
        index: Int? = null,
    ): S {
        val spec = defaultSpec()
        specApplier.accept(spec)
        if (index != null) {
            val specApplierUnique = uniquifySpec(spec, index)
            specApplierUnique.accept(spec)
        }
        return spec
    }
}
