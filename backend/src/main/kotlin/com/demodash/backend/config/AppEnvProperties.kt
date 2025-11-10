package com.demodash.backend.config

import jakarta.validation.constraints.NotBlank
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "app.env")
@Validated
data class AppEnvProperties(
    @field:NotBlank
    val provider: String = "local",
)
