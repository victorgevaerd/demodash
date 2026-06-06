package com.demodash.backend.modules.status.infrastructure.web.dto

import com.demodash.backend.common.security.serialization.SensitiveField
import java.time.ZonedDateTime

data class SystemStatusResponse(
    val updatedAt: ZonedDateTime,
    val dependencies: DependenciesResponse,
)

data class DependenciesResponse(
    val database: DatabaseResponse,
    val webserver: WebserverResponse,
    val email: EmailResponse,
)

data class EmailResponse(
    val status: String,
    @get:SensitiveField(superuserOnly = true)
    val provider: String?,
    @get:SensitiveField(superuserOnly = true)
    val smtp: EmailSmtpStatusResponse?,
    @get:SensitiveField(superuserOnly = true)
    val http: EmailHttpStatusResponse?,
)

data class EmailSmtpStatusResponse(
    val status: String?,
    val host: String?,
    val port: Int?,
    val latencia: Double?,
)

data class EmailHttpStatusResponse(
    val status: String?,
    val endpoint: String?,
)

data class DatabaseResponse(
    val status: String,
    @get:SensitiveField(superuserOnly = true)
    val maxConnections: Int?,
    @get:SensitiveField(superuserOnly = true)
    val openedConnections: Int?,
    @get:SensitiveField(superuserOnly = true)
    val latency: Double?,
    @get:SensitiveField(superuserOnly = true)
    val version: String?,
)

data class WebserverResponse(
    val status: String,
    @get:SensitiveField(superuserOnly = true)
    val provider: String?,
    @get:SensitiveField(superuserOnly = true)
    val environment: String?,
    @get:SensitiveField(superuserOnly = true)
    val timezone: String?,
    @get:SensitiveField(superuserOnly = true)
    val version: String?,
)
