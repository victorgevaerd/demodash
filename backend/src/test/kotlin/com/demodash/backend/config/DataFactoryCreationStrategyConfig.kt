package com.demodash.backend.config

import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryPersistentCreationStrategy
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

@Configuration
class DataFactoryCreationStrategyConfig {
    @Bean
    @Primary
    fun persistCreationStrategy(): DataFactoryCreationStrategy = DataFactoryPersistentCreationStrategy()
}
