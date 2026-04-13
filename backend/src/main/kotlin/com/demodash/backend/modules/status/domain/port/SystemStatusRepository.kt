package com.demodash.backend.modules.status.domain.port

import com.demodash.backend.modules.status.domain.model.DatabaseStatus

fun interface SystemStatusRepository {
    fun getDatabaseStatus(): DatabaseStatus
}
