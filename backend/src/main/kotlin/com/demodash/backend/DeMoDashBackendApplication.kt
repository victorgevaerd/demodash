package com.demodash.backend

import com.demodash.backend.config.AppEnvProperties
import com.demodash.backend.config.AppFrontendProperties
import com.demodash.backend.config.MailProperties
import com.demodash.backend.config.bootstrap.BootstrapProperties
import com.demodash.backend.config.security.dto.SecurityProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(
    AppEnvProperties::class,
    AppFrontendProperties::class,
    BootstrapProperties::class,
    MailProperties::class,
    SecurityProperties::class,
)
class DeMoDashBackendApplication

fun main(args: Array<String>) {
    runApplication<DeMoDashBackendApplication>(*args)
}
