package com.demodash.backend.modules.status.infrastructure.web.dto

data class StatusResponse(
    val status: String,
    val time: String,
    val databaseStatus: String,
)
