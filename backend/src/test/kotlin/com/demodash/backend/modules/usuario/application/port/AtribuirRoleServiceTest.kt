package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.application.impl.AtribuirRoleService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("AtribuirRoleService")
class AtribuirRoleServiceTest {
    @Mock
    private lateinit var jdbcTemplate: JdbcTemplate

    private val fixedClock = Clock.fixed(Instant.parse("2025-01-01T10:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: AtribuirRoleService

    private val usuarioId = UUID.randomUUID()
    private val roleId1 = UUID.randomUUID()
    private val roleId2 = UUID.randomUUID()
    private val roleId3 = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service = AtribuirRoleService(jdbcTemplate, fixedClock)
    }

    private fun givenActiveRoles(vararg roles: UUID) {
        whenever(jdbcTemplate.queryForList(any<String>(), eq(UUID::class.java), any()))
            .thenReturn(roles.toList())
    }

    private fun givenActiveUsuarios(vararg usuarios: UUID) {
        whenever(jdbcTemplate.queryForList(any<String>(), eq(UUID::class.java), any()))
            .thenReturn(usuarios.toList())
    }

    @Nested
    @DisplayName("atribuirRoles")
    inner class AtribuirRolesTests {
        @Test
        @DisplayName("Deve inserir todos os perfis quando nenhum está ativo e retornar true")
        fun `insere todos quando nenhum esta ativo`() {
            givenActiveRoles()

            val changed = service.atribuirRoles(usuarioId, setOf(roleId1, roleId2))

            assertThat(changed).isTrue()
            verify(jdbcTemplate, times(2)).update(
                argThat<String> { contains("INSERT") && contains("RL_USUARIO_ROLES") },
                any(),
                eq(usuarioId),
                any<UUID>(),
                any(),
            )
            verify(jdbcTemplate, never()).update(
                argThat<String> { contains("UPDATE") },
                any(),
                any(),
                any(),
            )
        }

        @Test
        @DisplayName("Deve inativar perfil removido e inserir novo perfil e retornar true")
        fun `inativa removido e insere novo`() {
            givenActiveRoles(roleId1)

            val changed = service.atribuirRoles(usuarioId, setOf(roleId2))

            assertThat(changed).isTrue()
            verify(jdbcTemplate).update(
                argThat<String> { contains("UPDATE") && contains("DATA_FIM") },
                any(),
                eq(usuarioId),
                eq(roleId1),
            )
            verify(jdbcTemplate).update(
                argThat<String> { contains("INSERT") && contains("RL_USUARIO_ROLES") },
                any(),
                eq(usuarioId),
                eq(roleId2),
                any(),
            )
        }

        @Test
        @DisplayName("Deve inativar todos os perfis quando roleIds é vazio e retornar true")
        fun `inativa todos para roleIds vazio`() {
            givenActiveRoles(roleId1, roleId2)

            val changed = service.atribuirRoles(usuarioId, emptySet())

            assertThat(changed).isTrue()
            verify(jdbcTemplate, times(2)).update(
                argThat<String> { contains("UPDATE") && contains("DATA_FIM") },
                any(),
                eq(usuarioId),
                any<UUID>(),
            )
            verify(jdbcTemplate, never()).update(
                argThat<String> { contains("INSERT") },
                any(),
                any(),
                any(),
                any(),
            )
        }

        @Test
        @DisplayName("Não deve tocar perfis já ativos que permanecem no conjunto e retornar false")
        fun `nao reinsere perfis ja ativos`() {
            givenActiveRoles(roleId1)

            val changed = service.atribuirRoles(usuarioId, setOf(roleId1))

            assertThat(changed).isFalse()
            verify(jdbcTemplate, never()).update(
                argThat<String> { contains("UPDATE") || contains("INSERT") },
                any(),
                any(),
                any(),
            )
        }
    }

    @Nested
    @DisplayName("definirUsuariosDoRole")
    inner class DefinirUsuariosDoRoleTests {
        @Test
        @DisplayName("Deve retornar conjunto vazio quando não há mudança")
        fun `retorna vazio quando sem mudanca`() {
            givenActiveUsuarios(usuarioId, roleId1)

            val afetados = service.definirUsuariosDoRole(roleId3, setOf(usuarioId, roleId1))

            assertThat(afetados).isEmpty()
        }

        @Test
        @DisplayName("Deve retornar IDs dos adicionados quando eram nenhum")
        fun `retorna adicionados quando nenhum ativo`() {
            givenActiveUsuarios()

            val afetados = service.definirUsuariosDoRole(roleId3, setOf(usuarioId, roleId1))

            assertThat(afetados).containsExactlyInAnyOrder(usuarioId, roleId1)
        }

        @Test
        @DisplayName("Deve retornar IDs de removidos e adicionados")
        fun `retorna removidos e adicionados`() {
            givenActiveUsuarios(usuarioId)

            val afetados = service.definirUsuariosDoRole(roleId3, setOf(roleId1))

            assertThat(afetados).containsExactlyInAnyOrder(usuarioId, roleId1)
        }

        @Test
        @DisplayName("Deve retornar IDs dos removidos quando novo conjunto é vazio")
        fun `retorna removidos quando novo conjunto vazio`() {
            givenActiveUsuarios(usuarioId, roleId1)

            val afetados = service.definirUsuariosDoRole(roleId3, emptySet())

            assertThat(afetados).containsExactlyInAnyOrder(usuarioId, roleId1)
        }
    }
}
