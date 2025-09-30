package com.demodash.backend.modules.status.infrastructure.persistence.repository

import com.demodash.backend.modules.status.domain.model.DatabaseStatus

fun interface StatusRepository {
    fun getDatabaseStatus(): DatabaseStatus
}
