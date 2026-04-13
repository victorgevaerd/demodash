package com.demodash.backend

import com.demodash.backend.config.AppEnvProperties
import com.demodash.backend.config.MailProperties
import com.demodash.backend.config.security.dto.SecurityProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(AppEnvProperties::class, MailProperties::class, SecurityProperties::class)
class DeMoDashBackendApplication

fun main(args: Array<String>) {
    runApplication<DeMoDashBackendApplication>(*args)
}
