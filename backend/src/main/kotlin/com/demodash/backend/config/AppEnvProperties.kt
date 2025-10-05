package com.demodash.backend.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.env")
data class AppEnvProperties(
    val provider: String = "local",
)
