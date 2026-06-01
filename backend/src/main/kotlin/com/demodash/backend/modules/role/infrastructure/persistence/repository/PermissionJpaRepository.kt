package com.demodash.backend.modules.role.infrastructure.persistence.repository

import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PermissionJpaRepository : JpaRepository<PermissionEntity, UUID> {
    fun findAllBySistema(sistema: Boolean): List<PermissionEntity>

    fun findAllByIdIn(ids: Collection<UUID>): List<PermissionEntity>
}
