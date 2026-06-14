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
    private fun persist(role: Role): Role {
        val permissionEntities =
            permissionJpaRepository
                .findAllByIdIn(role.permissions.map { it.id }.toSet())
                .toMutableSet()
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(role, permissionEntities)))
    }

    override fun save(role: Role): Role = persist(role)

    override fun update(role: Role): Role = persist(role)

    override fun findById(id: UUID): Role? = jpaRepository.findByIdWithPermissions(id)?.let { mapper.toDomain(it) }

    override fun findAll(pageable: Pageable): Page<Role> {
        // Pagina sem JOIN FETCH de coleção: paginação em SQL (firstResult/maxResults)
        // funciona normalmente. Se paginássemos junto com `LEFT JOIN FETCH r.permissions`
        // (uma coleção @ManyToMany), o Hibernate não consegue paginar via SQL e carrega
        // o resultado inteiro em memória para paginar (HHH90003004) — risco de OOM.
        val page = jpaRepository.findAll(pageable)
        val ids = page.content.map { it.id }.toSet()
        if (ids.isNotEmpty()) {
            // Dentro da mesma transação/persistence context, popula `permissions` nas
            // instâncias já carregadas em `page.content` (mesma identity map do Hibernate).
            jpaRepository.findAllByIdIn(ids)
        }
        return page.map { mapper.toDomain(it) }
    }

    override fun findByNomeIgnoreCase(nome: String): Role? =
        jpaRepository.findByNomeIgnoreCaseWithPermissions(nome)?.let { mapper.toDomain(it) }

    override fun existsByNomeIgnoreCaseAndIdNot(
        nome: String,
        excludeId: UUID,
    ): Boolean = jpaRepository.existsByNomeIgnoreCaseAndIdNot(nome, excludeId)

    override fun existsByNomeIgnoreCase(nome: String): Boolean = jpaRepository.existsByNomeIgnoreCase(nome)

    override fun deleteById(id: UUID) = jpaRepository.deleteById(id)

    override fun existsUsuariosWithRole(roleId: UUID): Boolean = jpaRepository.existsUsuariosWithRole(roleId)

    override fun findAllByIdIn(ids: Set<UUID>): List<Role> =
        jpaRepository.findAllByIdIn(ids).map { mapper.toDomain(it) }

    override fun findPadraoIds(): Set<UUID> = jpaRepository.findIdsByPadraoTrue()

    override fun countPadrao(): Long = jpaRepository.countByPadraoTrue()

    override fun count(): Long = jpaRepository.count()
}
