package com.demodash.backend.common.factory

import java.util.function.Supplier

class SpecValue<T> {
    private var value: T? = null
    private lateinit var defaultValueSupplier: Supplier<T>
    private var set = false

    fun set(value: T) {
        this.value = value
        this.set = true
    }

    fun isSet() = this.set

    fun setDefault(defaultValueSupplier: Supplier<T>) {
        this.defaultValueSupplier = defaultValueSupplier
    }

    fun get(): T {
        if (!this.set) {
            this.value = this.defaultValueSupplier.get()
            this.set = true
        }
        @Suppress("UNCHECKED_CAST")
        return this.value as T
    }

    fun clear() {
        this.value = null
        this.set = false
    }
}
