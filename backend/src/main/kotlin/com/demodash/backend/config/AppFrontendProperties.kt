package com.demodash.backend.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "app.frontend")
@Validated
data class AppFrontendProperties(
    val baseUrl: String = "http://localhost:3000",
)
