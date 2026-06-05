package com.demodash.backend.modules.status.domain.model

import java.time.ZonedDateTime

data class SystemStatus(
    val updatedAt: ZonedDateTime,
    val dependencies: DependenciesStatus,
)

data class DependenciesStatus(
    val database: DatabaseStatus,
    val webserver: WebserverStatus,
    val email: EmailStatus,
)

data class EmailStatus(
    val status: String,
    val provider: String,
    val smtp: EmailSmtpStatus?,
    val http: EmailHttpStatus?,
)

data class EmailSmtpStatus(
    val status: String,
    val host: String,
    val port: Int,
    val latencia: Double?,
)

data class EmailHttpStatus(
    val status: String,
    val endpoint: String,
)

data class DatabaseStatus(
    val status: String,
    val maxConnections: Int,
    val openedConnections: Int,
    val latency: Double,
    val version: String,
)

data class WebserverStatus(
    val status: String,
    val provider: String?,
    val environment: String?,
    val timezone: String?,
    val version: String?,
)
