package com.demodash.backend.modules.role.domain.port

import com.demodash.backend.modules.role.domain.model.Role
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.UUID

interface RoleRepository {
    fun save(role: Role): Role

    fun update(role: Role): Role

    fun findById(id: UUID): Role?

    fun findAll(pageable: Pageable): Page<Role>

    fun findAllBySistema(
        sistema: Boolean,
        pageable: Pageable,
    ): Page<Role>

    fun findByNomeIgnoreCase(nome: String): Role?

    fun existsByNomeIgnoreCaseAndIdNot(
        nome: String,
        excludeId: UUID,
    ): Boolean

    fun existsByNomeIgnoreCase(nome: String): Boolean

    fun deleteById(id: UUID)

    fun existsUsuariosWithRole(roleId: UUID): Boolean

    fun findAllByIdIn(ids: Set<UUID>): List<Role>
}
