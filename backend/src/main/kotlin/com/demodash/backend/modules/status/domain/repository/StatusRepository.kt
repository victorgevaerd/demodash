package com.demodash.backend.modules.status.domain.repository

import com.demodash.backend.modules.status.domain.model.DatabaseStatus

fun interface StatusRepository {
    fun getDatabaseStatus(): DatabaseStatus
}
