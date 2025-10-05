package com.demodash.backend

import com.demodash.backend.config.AppEnvProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(AppEnvProperties::class)
class DeMoDashBackendApplication

fun main(args: Array<String>) {
    runApplication<DeMoDashBackendApplication>(*args)
}
