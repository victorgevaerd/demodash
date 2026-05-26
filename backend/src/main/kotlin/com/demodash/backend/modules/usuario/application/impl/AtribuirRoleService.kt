package com.demodash.backend.modules.usuario.application.impl

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class AtribuirRoleService(
    private val jdbcTemplate: JdbcTemplate,
) {
    @Transactional
    fun atribuirRoles(
        usuarioId: UUID,
        roleIds: Set<UUID>,
    ) {
        jdbcTemplate.update(
            "DELETE FROM demodash.TB_USUARIO_ROLES WHERE USUARIO_ID = ?",
            usuarioId,
        )
        roleIds.forEach { roleId ->
            jdbcTemplate.update(
                "INSERT INTO demodash.TB_USUARIO_ROLES (USUARIO_ID, ROLE_ID) VALUES (?, ?)",
                usuarioId,
                roleId,
            )
        }
    }
}
