package com.demodash.backend.modules.role.domain.port

import com.demodash.backend.modules.role.domain.model.Permission
import java.util.UUID

interface PermissionRepository {
    fun findAll(): List<Permission>

    fun findAllBySistema(sistema: Boolean): List<Permission>

    fun findById(id: UUID): Permission?

    fun findAllByIdIn(ids: Set<UUID>): List<Permission>
}
