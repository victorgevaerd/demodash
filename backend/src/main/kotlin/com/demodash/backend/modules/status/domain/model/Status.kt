package com.demodash.backend.modules.status.domain.model

import java.time.ZonedDateTime

data class Status(
    val status: String,
    val timestamp: ZonedDateTime,
    val dbStatus: String,
)
