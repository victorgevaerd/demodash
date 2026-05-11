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
import org.springframework.jdbc.core.JdbcTemplate
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("AtribuirRoleService")
class AtribuirRoleServiceTest {
    @Mock private lateinit var jdbcTemplate: JdbcTemplate

    private lateinit var service: AtribuirRoleService

    private val usuarioId = UUID.randomUUID()
    private val roleId1 = UUID.randomUUID()
    private val roleId2 = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service = AtribuirRoleService(jdbcTemplate)
    }

    @Test
    @DisplayName("Deve executar DELETE seguido de INSERT para cada roleId")
    fun `deve executar DELETE e INSERT para cada roleId`() {
        service.atribuirRoles(usuarioId, setOf(roleId1, roleId2))

        verify(jdbcTemplate).update(
            argThat<String> { contains("DELETE") && contains("TB_USUARIO_ROLES") },
            eq(usuarioId),
        )
        verify(jdbcTemplate, times(2)).update(
            argThat<String> { contains("INSERT") && contains("TB_USUARIO_ROLES") },
            eq(usuarioId),
            any<UUID>(),
        )
    }

    @Test
    @DisplayName("Deve executar somente o DELETE quando roleIds é vazio")
    fun `deve executar somente DELETE para roleIds vazio`() {
        service.atribuirRoles(usuarioId, emptySet())

        verify(jdbcTemplate).update(
            argThat<String> { contains("DELETE") && contains("TB_USUARIO_ROLES") },
            eq(usuarioId),
        )
        verify(jdbcTemplate, never()).update(
            argThat<String> { contains("INSERT") },
            any(),
        )
    }
}
