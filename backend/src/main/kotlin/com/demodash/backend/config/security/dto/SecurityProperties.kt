package com.demodash.backend.config.security.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "app.security")
@Validated
data class SecurityProperties(
    @field:Valid
    val hashing: HashingProperties,
    @field:Valid
    val cors: CorsProperties,
)

data class CorsProperties(
    @field:NotEmpty
    val allowedOrigins: List<String>,
)

data class HashingProperties(
    @field:Valid
    val argon2: Argon2Properties,
)

data class Argon2Properties(
    @field:Min(16)
    val saltLength: Int,
    @field:Min(32)
    val hashLength: Int,
    @field:Min(1)
    val parallelism: Int,
    // 4 MiB
    @field:Min(4096)
    val memory: Int,
    @field:Min(1)
    val iterations: Int,
)
