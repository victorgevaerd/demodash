package com.demodash.backend.modules.role.infrastructure.persistence.repository

import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.port.PermissionRepository
import com.demodash.backend.modules.role.infrastructure.persistence.mapper.PermissionPersistenceMapper
import java.util.UUID

class PermissionRepositoryImpl(
    private val jpaRepository: PermissionJpaRepository,
    private val mapper: PermissionPersistenceMapper,
) : PermissionRepository {
    override fun findAll(): List<Permission> = jpaRepository.findAll().map { mapper.toDomain(it) }

    override fun findAllBySistema(sistema: Boolean): List<Permission> =
        jpaRepository.findAllBySistema(sistema).map { mapper.toDomain(it) }

    override fun findById(id: UUID): Permission? = jpaRepository.findById(id).orElse(null)?.let { mapper.toDomain(it) }

    override fun findAllByIdIn(ids: Set<UUID>): List<Permission> =
        jpaRepository.findAllByIdIn(ids).map { mapper.toDomain(it) }
}
