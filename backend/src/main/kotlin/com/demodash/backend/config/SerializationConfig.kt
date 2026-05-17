package com.demodash.backend.config

import com.demodash.backend.common.security.serialization.SensitiveFieldSerializerModifier
import com.fasterxml.jackson.databind.Module
import com.fasterxml.jackson.databind.module.SimpleModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SerializationConfig {
    @Bean
    fun sensitiveFieldModule(): Module =
        SimpleModule("SensitiveFieldModule").apply {
            setSerializerModifier(SensitiveFieldSerializerModifier())
        }
}
