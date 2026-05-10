package com.demodash.backend.modules.role.infrastructure.persistence.repository

import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.role.infrastructure.persistence.mapper.PermissionPersistenceMapper
import com.demodash.backend.modules.role.infrastructure.persistence.mapper.RolePersistenceMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository("roleRepositoryImpl")
class RoleRepositoryImpl(
    private val jpaRepository: RoleJpaRepository,
    private val permissionJpaRepository: PermissionJpaRepository,
    private val mapper: RolePersistenceMapper,
    private val permissionMapper: PermissionPersistenceMapper,
) : RoleRepository {
    override fun save(role: Role): Role {
        val permissionEntities =
            permissionJpaRepository
                .findAllByIdIn(role.permissions.map { it.id }.toSet())
                .toMutableSet()
        val entity = mapper.toEntity(role, permissionEntities)
        return mapper.toDomain(jpaRepository.save(entity))
    }

    override fun update(role: Role): Role {
        val permissionEntities =
            permissionJpaRepository
                .findAllByIdIn(role.permissions.map { it.id }.toSet())
                .toMutableSet()
        val entity = mapper.toEntity(role, permissionEntities)
        return mapper.toDomain(jpaRepository.save(entity))
    }

    override fun findById(id: UUID): Role? = jpaRepository.findByIdWithPermissions(id)?.let { mapper.toDomain(it) }

    override fun findAll(pageable: Pageable): Page<Role> =
        jpaRepository.findAllWithPermissions(pageable).map { mapper.toDomain(it) }

    override fun findAllBySistema(
        sistema: Boolean,
        pageable: Pageable,
    ): Page<Role> = jpaRepository.findAllBySistemaWithPermissions(sistema, pageable).map { mapper.toDomain(it) }

    override fun findByNomeIgnoreCase(nome: String): Role? =
        jpaRepository.findByNomeIgnoreCase(nome)?.let {
            jpaRepository.findByIdWithPermissions(it.id)?.let { full -> mapper.toDomain(full) }
        }

    override fun existsByNomeIgnoreCaseAndIdNot(
        nome: String,
        excludeId: UUID,
    ): Boolean = jpaRepository.existsByNomeIgnoreCaseAndIdNot(nome, excludeId)

    override fun existsByNomeIgnoreCase(nome: String): Boolean = jpaRepository.existsByNomeIgnoreCase(nome)

    override fun deleteById(id: UUID) = jpaRepository.deleteById(id)

    override fun existsUsuariosWithRole(roleId: UUID): Boolean = jpaRepository.existsUsuariosWithRole(roleId)
}
