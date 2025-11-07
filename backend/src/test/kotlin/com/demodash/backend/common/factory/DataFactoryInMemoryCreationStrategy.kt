package com.demodash.backend.common.factory

class DataFactoryInMemoryCreationStrategy : DataFactoryCreationStrategy {
    override fun isPersistent(): Boolean = false
}
