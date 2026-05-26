package com.demodash.backend.modules.usuario.application.impl

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.sql.Timestamp
import java.time.Clock
import java.util.UUID

@Service
class AtribuirRoleService(
    private val jdbcTemplate: JdbcTemplate,
    private val clock: Clock,
) {
    /**
     * Define o conjunto ativo de perfis de um usuário de forma temporal:
     * - Perfis que entram recebem uma nova linha com DATA_INICIO.
     * - Perfis que saem têm DATA_FIM preenchido (soft-delete), preservando o histórico.
     * - Perfis que permanecem não são tocados.
     */
    @Transactional
    fun atribuirRoles(
        usuarioId: UUID,
        roleIds: Set<UUID>,
    ) {
        val now = Timestamp.from(clock.instant())

        val activeRoleIds =
            jdbcTemplate
                .queryForList(
                    "SELECT ROLE_ID FROM demodash.TB_USUARIO_ROLES WHERE USUARIO_ID = ? AND DATA_FIM IS NULL",
                    UUID::class.java,
                    usuarioId,
                ).toSet()

        (activeRoleIds - roleIds).forEach { roleId ->
            jdbcTemplate.update(
                "UPDATE demodash.TB_USUARIO_ROLES SET DATA_FIM = ? WHERE USUARIO_ID = ? AND ROLE_ID = ? AND DATA_FIM IS NULL",
                now,
                usuarioId,
                roleId,
            )
        }

        (roleIds - activeRoleIds).forEach { roleId ->
            jdbcTemplate.update(
                "INSERT INTO demodash.TB_USUARIO_ROLES (ID, USUARIO_ID, ROLE_ID, DATA_INICIO) VALUES (?, ?, ?, ?)",
                UUID.randomUUID(),
                usuarioId,
                roleId,
                now,
            )
        }
    }

    /**
     * Define o conjunto ativo de usuários de um perfil de forma temporal (eixo perfil→usuários).
     * Não afeta os demais perfis dos usuários — opera exclusivamente neste role_id.
     */
    @Transactional
    fun definirUsuariosDoRole(
        roleId: UUID,
        usuarioIds: Set<UUID>,
    ) {
        val now = Timestamp.from(clock.instant())

        val activeUsuarioIds =
            jdbcTemplate
                .queryForList(
                    "SELECT USUARIO_ID FROM demodash.TB_USUARIO_ROLES WHERE ROLE_ID = ? AND DATA_FIM IS NULL",
                    UUID::class.java,
                    roleId,
                ).toSet()

        (activeUsuarioIds - usuarioIds).forEach { usuarioId ->
            jdbcTemplate.update(
                "UPDATE demodash.TB_USUARIO_ROLES SET DATA_FIM = ? WHERE ROLE_ID = ? AND USUARIO_ID = ? AND DATA_FIM IS NULL",
                now,
                roleId,
                usuarioId,
            )
        }

        (usuarioIds - activeUsuarioIds).forEach { usuarioId ->
            jdbcTemplate.update(
                "INSERT INTO demodash.TB_USUARIO_ROLES (ID, USUARIO_ID, ROLE_ID, DATA_INICIO) VALUES (?, ?, ?, ?)",
                UUID.randomUUID(),
                usuarioId,
                roleId,
                now,
            )
        }
    }
}
