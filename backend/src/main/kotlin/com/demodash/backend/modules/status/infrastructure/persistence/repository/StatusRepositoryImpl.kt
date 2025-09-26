package com.demodash.backend.modules.status.infrastructure.persistence.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Repository

@Repository
class StatusRepositoryImpl : StatusRepository {
    @PersistenceContext
    private lateinit var entityManager: EntityManager

    override fun getDbStatus(): String =
        try {
            entityManager.createNativeQuery("SELECT 1").singleResult
            "OK"
        } catch (_: Exception) {
            "ERROR"
        }
}
