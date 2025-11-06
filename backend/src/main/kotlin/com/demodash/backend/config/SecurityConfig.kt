package com.demodash.backend.config

import jakarta.validation.constraints.Min
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.validation.annotation.Validated

@Configuration
@Validated
class SecurityConfig(
    @Value("\${app.security.hashing.argon2.salt-length}")
    @field:Min(16)
    private val saltLength: Int,
    @Value("\${app.security.hashing.argon2.hash-length}")
    @field:Min(32)
    private val hashLength: Int,
    @Value("\${app.security.hashing.argon2.parallelism}")
    @field:Min(1)
    private val parallelism: Int,
    @Value("\${app.security.hashing.argon2.memory}")
    @field:Min(4096) // 4 MiB
    private val memory: Int,
    @Value("\${app.security.hashing.argon2.iterations}")
    @field:Min(1)
    private val iterations: Int,
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        val defaultEncoderId = "argon2id"
        val encoders = mutableMapOf<String, PasswordEncoder>()

        encoders[defaultEncoderId] =
            Argon2PasswordEncoder(
                saltLength,
                hashLength,
                parallelism,
                memory,
                iterations,
            )

        return DelegatingPasswordEncoder(defaultEncoderId, encoders)
    }

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                auth.anyRequest().permitAll()
            }

        return http.build()
    }
}
