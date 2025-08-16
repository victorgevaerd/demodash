package com.demodash.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class DeMoDashBackendApplication

fun main(args: Array<String>) {
    runApplication<DeMoDashBackendApplication>(*args)
}
