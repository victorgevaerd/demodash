package com.demodash.backend.modules.status.infrastructure.web.dto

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
    val maxConnections: Int,
    val openedConnections: Int,
    val latency: Double,
    val version: String,
)

data class WebserverResponse(
    val status: String,
    val provider: String?,
    val environment: String?,
    val timezone: String?,
    val version: String?,
)
