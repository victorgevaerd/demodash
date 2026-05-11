package com.demodash.backend.modules.role.infrastructure.persistence.repository

import com.demodash.backend.modules.role.infrastructure.persistence.entity.RoleEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface RoleJpaRepository : JpaRepository<RoleEntity, UUID> {
    @Query(
        value = "SELECT DISTINCT r FROM RoleEntity r LEFT JOIN FETCH r.permissions",
        countQuery = "SELECT COUNT(r) FROM RoleEntity r",
    )
    fun findAllWithPermissions(pageable: Pageable): Page<RoleEntity>

    @Query(
        value = "SELECT DISTINCT r FROM RoleEntity r LEFT JOIN FETCH r.permissions WHERE r.sistema = :sistema",
        countQuery = "SELECT COUNT(r) FROM RoleEntity r WHERE r.sistema = :sistema",
    )
    fun findAllBySistemaWithPermissions(
        @Param("sistema") sistema: Boolean,
        pageable: Pageable,
    ): Page<RoleEntity>

    @Query("SELECT r FROM RoleEntity r LEFT JOIN FETCH r.permissions WHERE r.id = :id")
    fun findByIdWithPermissions(
        @Param("id") id: UUID,
    ): RoleEntity?

    fun findByNomeIgnoreCase(nome: String): RoleEntity?

    @Query("SELECT r FROM RoleEntity r LEFT JOIN FETCH r.permissions WHERE LOWER(r.nome) = LOWER(:nome)")
    fun findByNomeIgnoreCaseWithPermissions(
        @Param("nome") nome: String,
    ): RoleEntity?

    fun existsByNomeIgnoreCaseAndIdNot(
        nome: String,
        id: UUID,
    ): Boolean

    fun existsByNomeIgnoreCase(nome: String): Boolean

    @Query("SELECT COUNT(u) > 0 FROM UsuarioEntity u JOIN u.roles r WHERE r.id = :roleId")
    fun existsUsuariosWithRole(
        @Param("roleId") roleId: UUID,
    ): Boolean

    @Query("SELECT DISTINCT r FROM RoleEntity r LEFT JOIN FETCH r.permissions WHERE r.id IN :ids")
    fun findAllByIdIn(
        @Param("ids") ids: Set<UUID>,
    ): List<RoleEntity>
}
