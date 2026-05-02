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

    fun existsByNomeIgnoreCaseAndIdNot(
        nome: String,
        id: UUID,
    ): Boolean

    fun existsByNomeIgnoreCase(nome: String): Boolean

    @Query(
        value = """
            SELECT COUNT(ur.USUARIO_ID) > 0
            FROM demodash.TB_USUARIO_ROLES ur
            WHERE ur.ROLE_ID = :roleId
        """,
        nativeQuery = true,
    )
    fun existsUsuariosWithRole(
        @Param("roleId") roleId: UUID,
    ): Boolean
}
