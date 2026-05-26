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
