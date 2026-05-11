package com.demodash.backend.modules.membro.infrastructure.persistence.repository

import com.demodash.backend.modules.membro.infrastructure.persistence.entity.MembroEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MembroJpaRepository : JpaRepository<MembroEntity, UUID> {
    fun findByEmailIgnoreCase(email: String): MembroEntity?

    fun findByIdDeMolay(idDeMolay: String): MembroEntity?

    fun existsByEmailIgnoreCase(email: String): Boolean

    fun existsByIdDeMolay(idDeMolay: String): Boolean
}
