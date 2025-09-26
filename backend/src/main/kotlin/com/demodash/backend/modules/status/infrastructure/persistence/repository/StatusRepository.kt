package com.demodash.backend.modules.status.infrastructure.persistence.repository

interface StatusRepository {
    fun getDbStatus(): String
}
