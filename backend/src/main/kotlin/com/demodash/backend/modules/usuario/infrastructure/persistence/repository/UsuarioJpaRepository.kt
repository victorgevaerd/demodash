package com.demodash.backend.modules.usuario.infrastructure.persistence.repository

import com.demodash.backend.modules.usuario.infrastructure.persistence.entity.UsuarioEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface UsuarioJpaRepository : JpaRepository<UsuarioEntity, UUID> {
    fun findByUsernameIgnoreCase(username: String): UsuarioEntity?

    fun findAllByAtivoTrue(pageable: Pageable): Page<UsuarioEntity>

    fun findByEmailIgnoreCase(email: String): UsuarioEntity?

    fun existsBySuperuserTrue(): Boolean

    fun countBySuperuserTrueAndAtivoTrue(): Long

    @Query(
        value = """
            SELECT DISTINCT p.NOME
            FROM demodash.TB_PERMISSIONS p
            JOIN demodash.TB_ROLE_PERMISSIONS rp ON p.ID = rp.PERMISSION_ID
            JOIN demodash.TB_USUARIO_ROLES ur ON rp.ROLE_ID = ur.ROLE_ID
            JOIN demodash.TB_USUARIOS u ON ur.USUARIO_ID = u.ID
            WHERE LOWER(u.EMAIL) = LOWER(:email)
              AND ur.DATA_FIM IS NULL
        """,
        nativeQuery = true,
    )
    fun findPermissionNomesByEmailIgnoreCase(
        @Param("email") email: String,
    ): List<String>

    @Query(
        value = """
            SELECT u.EMAIL
            FROM demodash.TB_USUARIOS u
            JOIN demodash.TB_USUARIO_ROLES ur ON u.ID = ur.USUARIO_ID
            WHERE ur.ROLE_ID = :roleId
              AND ur.DATA_FIM IS NULL
        """,
        nativeQuery = true,
    )
    fun findEmailsByRoleId(
        @Param("roleId") roleId: UUID,
    ): List<String>

    @Query("SELECT u.email FROM UsuarioEntity u WHERE u.id IN :ids")
    fun findEmailsByIds(
        @Param("ids") ids: Collection<UUID>,
    ): List<String>

    @Query(
        value = """
            SELECT u.*
            FROM demodash.TB_USUARIOS u
            JOIN demodash.TB_USUARIO_ROLES ur ON u.ID = ur.USUARIO_ID
            WHERE ur.ROLE_ID = :roleId
              AND ur.DATA_FIM IS NULL
        """,
        nativeQuery = true,
    )
    fun findActiveUsersByRoleId(
        @Param("roleId") roleId: UUID,
    ): List<UsuarioEntity>
}
