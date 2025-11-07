package com.demodash.backend.common.factory

class DataFactoryPersistentCreationStrategy : DataFactoryCreationStrategy {
    override fun isPersistent(): Boolean = true
}
