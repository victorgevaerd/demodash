package com.demodash.backend.modules.usuario.application

import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.application.impl.AtribuirRoleService
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import java.util.UUID

@DisplayName("AtribuirRoleService — modelo temporal")
class AtribuirRoleServiceIT : BaseIntegrationTest() {
    @Autowired private lateinit var atribuirRoleService: AtribuirRoleService

    @Autowired private lateinit var usuarioRepository: UsuarioRepository

    @Autowired private lateinit var jdbcTemplate: JdbcTemplate

    private lateinit var usuarioId: UUID
    private lateinit var roleId1: UUID
    private lateinit var roleId2: UUID

    @BeforeEach
    fun setup() {
        val usuario = usuarioFactory.create { it.superuser.set(true) }
        usuarioId = usuario.id
        roleId1 = roleFactory.create().id
        roleId2 = roleFactory.create().id
    }

    private fun countAtivas(usuarioId: UUID) =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM demodash.TB_USUARIO_ROLES WHERE USUARIO_ID = ? AND DATA_FIM IS NULL",
            Long::class.java,
            usuarioId,
        )!!

    private fun countTotal(usuarioId: UUID) =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM demodash.TB_USUARIO_ROLES WHERE USUARIO_ID = ?",
            Long::class.java,
            usuarioId,
        )!!

    @Test
    @DisplayName("Atribuição cria linha com DATA_INICIO e sem DATA_FIM")
    fun `atribuicao cria linha ativa com data inicio`() {
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1))

        val dataInicio =
            jdbcTemplate.queryForObject(
                "SELECT DATA_INICIO FROM demodash.TB_USUARIO_ROLES WHERE USUARIO_ID = ? AND ROLE_ID = ? AND DATA_FIM IS NULL",
                java.sql.Timestamp::class.java,
                usuarioId,
                roleId1,
            )

        assertThat(dataInicio).isNotNull()
        assertThat(countAtivas(usuarioId)).isEqualTo(1L)
    }

    @Test
    @DisplayName("Desatribuição preenche DATA_FIM e preserva a linha no BD")
    fun `desatribuicao preserva linha com data fim preenchida`() {
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1))
        atribuirRoleService.atribuirRoles(usuarioId, emptySet())

        assertThat(countAtivas(usuarioId)).isEqualTo(0L)
        assertThat(countTotal(usuarioId)).isEqualTo(1L)

        val dataFim =
            jdbcTemplate.queryForObject(
                "SELECT DATA_FIM FROM demodash.TB_USUARIO_ROLES WHERE USUARIO_ID = ?",
                java.sql.Timestamp::class.java,
                usuarioId,
            )
        assertThat(dataFim).isNotNull()
    }

    @Test
    @DisplayName("Índice parcial impede duas atribuições ativas do mesmo par")
    fun `indice parcial impede duas atribuicoes ativas do mesmo par`() {
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1))

        assertThrows<DataIntegrityViolationException> {
            jdbcTemplate.update(
                "INSERT INTO demodash.TB_USUARIO_ROLES (ID, USUARIO_ID, ROLE_ID, DATA_INICIO) VALUES (?, ?, ?, timezone('utc', now()))",
                UUID.randomUUID(),
                usuarioId,
                roleId1,
            )
        }
    }

    @Test
    @DisplayName("Reatribuição de perfil inativado cria nova linha ativa")
    fun `reatribuicao cria nova linha ativa`() {
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1))
        atribuirRoleService.atribuirRoles(usuarioId, emptySet())
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1))

        assertThat(countAtivas(usuarioId)).isEqualTo(1L)
        assertThat(countTotal(usuarioId)).isEqualTo(2L)
    }

    @Test
    @DisplayName("findPermissoesByEmail retorna apenas permissões de atribuições ativas")
    fun `findPermissoesByEmail retorna so permissoes ativas`() {
        val perm1 = permissionFactory.create { it.nome.set("RECURSO:PERM1") }
        val perm2 = permissionFactory.create { it.nome.set("RECURSO:PERM2") }
        val role1 = roleFactory.create { it.permissions.set(setOf(perm1)) }
        val role2 = roleFactory.create { it.permissions.set(setOf(perm2)) }
        val usuario = usuarioFactory.create { it.superuser.set(true) }

        atribuirRoleService.atribuirRoles(usuario.id, setOf(role1.id, role2.id))
        atribuirRoleService.atribuirRoles(usuario.id, setOf(role1.id)) // inativa role2

        val permissoes = usuarioRepository.findPermissoesByEmail(usuario.email)
        assertThat(permissoes).contains("RECURSO:PERM1").doesNotContain("RECURSO:PERM2")
    }

    @Test
    @DisplayName("roleIds no domínio reflete apenas atribuições ativas")
    fun `roleIds reflete somente atribuicoes ativas`() {
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1, roleId2))
        atribuirRoleService.atribuirRoles(usuarioId, setOf(roleId1)) // inativa roleId2

        val usuario = usuarioRepository.findOneById(usuarioId)
        assertThat(usuario.roleIds).containsExactly(roleId1)
    }
}
