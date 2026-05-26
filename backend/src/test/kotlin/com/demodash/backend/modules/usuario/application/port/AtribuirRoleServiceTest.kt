package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.application.impl.AtribuirRoleService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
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
    @Mock private lateinit var jdbcTemplate: JdbcTemplate

    private val fixedClock = Clock.fixed(Instant.parse("2025-01-01T10:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: AtribuirRoleService

    private val usuarioId = UUID.randomUUID()
    private val roleId1 = UUID.randomUUID()
    private val roleId2 = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service = AtribuirRoleService(jdbcTemplate, fixedClock)
    }

    private fun givenActiveRoles(vararg roles: UUID) {
        whenever(jdbcTemplate.queryForList(any<String>(), eq(UUID::class.java), any()))
            .thenReturn(roles.toList())
    }

    @Test
    @DisplayName("Deve inserir todos os perfis quando nenhum está ativo")
    fun `insere todos quando nenhum esta ativo`() {
        givenActiveRoles()

        service.atribuirRoles(usuarioId, setOf(roleId1, roleId2))

        verify(jdbcTemplate, times(2)).update(
            argThat<String> { contains("INSERT") && contains("TB_USUARIO_ROLES") },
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
    @DisplayName("Deve inativar perfil removido e inserir novo perfil")
    fun `inativa removido e insere novo`() {
        givenActiveRoles(roleId1)

        service.atribuirRoles(usuarioId, setOf(roleId2))

        verify(jdbcTemplate).update(
            argThat<String> { contains("UPDATE") && contains("DATA_FIM") },
            any(),
            eq(usuarioId),
            eq(roleId1),
        )
        verify(jdbcTemplate).update(
            argThat<String> { contains("INSERT") && contains("TB_USUARIO_ROLES") },
            any(),
            eq(usuarioId),
            eq(roleId2),
            any(),
        )
    }

    @Test
    @DisplayName("Deve inativar todos os perfis quando roleIds é vazio")
    fun `inativa todos para roleIds vazio`() {
        givenActiveRoles(roleId1, roleId2)

        service.atribuirRoles(usuarioId, emptySet())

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
    @DisplayName("Não deve tocar perfis já ativos que permanecem no conjunto")
    fun `nao reinsere perfis ja ativos`() {
        givenActiveRoles(roleId1)

        service.atribuirRoles(usuarioId, setOf(roleId1))

        verify(jdbcTemplate, never()).update(
            argThat<String> { contains("UPDATE") || contains("INSERT") },
            any(),
            any(),
            any(),
        )
    }
}
