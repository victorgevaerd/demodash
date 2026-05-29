package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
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
) : AtribuirRoleUseCase {
    /**
     * Define o conjunto ativo de perfis de um usuário de forma temporal:
     * - Perfis que entram recebem uma nova linha com DATA_INICIO.
     * - Perfis que saem têm DATA_FIM preenchido (soft-delete), preservando o histórico.
     * - Perfis que permanecem não são tocados.
     */
    @Transactional
    override fun atribuirRoles(
        usuarioId: UUID,
        roleIds: Set<UUID>,
    ): Boolean {
        val now = Timestamp.from(clock.instant())

        val activeRoleIds =
            jdbcTemplate
                .queryForList(
                    "SELECT ROLE_ID FROM demodash.RL_USUARIO_ROLES WHERE USUARIO_ID = ? AND DATA_FIM IS NULL",
                    UUID::class.java,
                    usuarioId,
                ).toSet()

        val removidos = activeRoleIds - roleIds
        val adicionados = roleIds - activeRoleIds

        removidos.forEach { roleId ->
            jdbcTemplate.update(
                "UPDATE demodash.RL_USUARIO_ROLES SET DATA_FIM = ? WHERE USUARIO_ID = ? AND ROLE_ID = ? AND DATA_FIM IS NULL",
                now,
                usuarioId,
                roleId,
            )
        }

        adicionados.forEach { roleId ->
            jdbcTemplate.update(
                "INSERT INTO demodash.RL_USUARIO_ROLES (ID, USUARIO_ID, ROLE_ID, DATA_INICIO) VALUES (?, ?, ?, ?)",
                UUID.randomUUID(),
                usuarioId,
                roleId,
                now,
            )
        }

        return removidos.isNotEmpty() || adicionados.isNotEmpty()
    }

    /**
     * Define o conjunto ativo de usuários de um perfil de forma temporal (eixo perfil→usuários).
     * Não afeta os demais perfis dos usuários — opera exclusivamente neste role_id.
     */
    @Transactional
    override fun definirUsuariosDoRole(
        roleId: UUID,
        usuarioIds: Set<UUID>,
    ): Set<UUID> {
        val now = Timestamp.from(clock.instant())

        val activeUsuarioIds =
            jdbcTemplate
                .queryForList(
                    "SELECT USUARIO_ID FROM demodash.RL_USUARIO_ROLES WHERE ROLE_ID = ? AND DATA_FIM IS NULL",
                    UUID::class.java,
                    roleId,
                ).toSet()

        val removidos = activeUsuarioIds - usuarioIds
        val adicionados = usuarioIds - activeUsuarioIds

        removidos.forEach { usuarioId ->
            jdbcTemplate.update(
                "UPDATE demodash.RL_USUARIO_ROLES SET DATA_FIM = ? WHERE ROLE_ID = ? AND USUARIO_ID = ? AND DATA_FIM IS NULL",
                now,
                roleId,
                usuarioId,
            )
        }

        adicionados.forEach { usuarioId ->
            jdbcTemplate.update(
                "INSERT INTO demodash.RL_USUARIO_ROLES (ID, USUARIO_ID, ROLE_ID, DATA_INICIO) VALUES (?, ?, ?, ?)",
                UUID.randomUUID(),
                usuarioId,
                roleId,
                now,
            )
        }

        return removidos + adicionados
    }
}
