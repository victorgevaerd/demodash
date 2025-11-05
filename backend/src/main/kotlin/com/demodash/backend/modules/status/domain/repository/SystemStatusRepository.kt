package com.demodash.backend.modules.status.domain.repository

import com.demodash.backend.modules.status.domain.model.DatabaseStatus

fun interface SystemStatusRepository {
    fun getDatabaseStatus(): DatabaseStatus
}
