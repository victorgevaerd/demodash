package com.demodash.backend.config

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
    private val securityProperties: SecurityProperties,
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        val defaultEncoderId = "argon2id"
        val encoders = mutableMapOf<String, PasswordEncoder>()

        val argonProps = securityProperties.hashing.argon2
        encoders[defaultEncoderId] =
            Argon2PasswordEncoder(
                argonProps.saltLength,
                argonProps.hashLength,
                argonProps.parallelism,
                argonProps.memory,
                argonProps.iterations,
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
