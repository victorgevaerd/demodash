package com.demodash.backend.modules.role.application

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.impl.DeletarRoleService
import com.demodash.backend.modules.role.application.port.DeletarRoleUseCase
import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.exception.RoleSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("DeletarRoleService")
class DeletarRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    @Mock private lateinit var sessionInvalidacaoService: SessionInvalidacaoUseCase

    private lateinit var service: DeletarRoleUseCase

    private val permissao = Permission(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false)
    private val roleId = UUID.randomUUID()

    private val roleExistente =
        Role(
            id = roleId,
            nome = "Secretário",
            descricao = null,
            sistema = false,
            padrao = false,
            permissions = setOf(permissao),
            createdAt = Instant.parse("2025-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
        )

    @BeforeEach
    fun setup() {
        service = DeletarRoleService(roleRepository, sessionInvalidacaoService)
    }

    @Test
    @DisplayName("Deve deletar role com sucesso")
    fun `deve deletar role com sucesso`() {
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsUsuariosWithRole(roleId)).thenReturn(false)

        service.execute(roleId, callerSuperuser = false)

        verify(sessionInvalidacaoService).invalidarSessoesDosUsuariosComRole(roleId)
        verify(roleRepository).deleteById(roleId)
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando role não existe")
    fun `deve lancar ResourceNotFoundException quando role nao existe`() {
        whenever(roleRepository.findById(roleId)).thenReturn(null)

        assertThrows<ResourceNotFoundException> { service.execute(roleId, callerSuperuser = false) }

        verify(roleRepository, never()).deleteById(any())
        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuariosComRole(any())
    }

    @Test
    @DisplayName("Deve lançar RoleSistemaRequerAdminException quando non-superuser tenta deletar role de sistema")
    fun `deve lancar RoleSistemaRequerAdminException quando non superuser tenta deletar role de sistema`() {
        val roleSistema = roleExistente.copy(sistema = true, nome = "ROOT")
        whenever(roleRepository.findById(roleId)).thenReturn(roleSistema)

        assertThrows<RoleSistemaRequerAdminException> { service.execute(roleId, callerSuperuser = false) }

        verify(roleRepository, never()).deleteById(any())
        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuariosComRole(any())
    }

    @Test
    @DisplayName("Superuser deve deletar role de sistema com sucesso")
    fun `superuser deve deletar role de sistema com sucesso`() {
        val roleSistema = roleExistente.copy(sistema = true, nome = "ROOT")
        whenever(roleRepository.findById(roleId)).thenReturn(roleSistema)
        whenever(roleRepository.existsUsuariosWithRole(roleId)).thenReturn(false)

        service.execute(roleId, callerSuperuser = true)

        verify(sessionInvalidacaoService).invalidarSessoesDosUsuariosComRole(roleId)
        verify(roleRepository).deleteById(roleId)
    }

    @Test
    @DisplayName("Deve lançar ConflictException quando role está atribuído a usuários")
    fun `deve lancar ConflictException quando role esta atribuido a usuarios`() {
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsUsuariosWithRole(roleId)).thenReturn(true)

        assertThrows<ConflictException> { service.execute(roleId, callerSuperuser = false) }

        verify(roleRepository, never()).deleteById(any())
        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuariosComRole(any())
    }

    @Test
    @DisplayName("Deve invalidar sessões antes de deletar")
    fun `deve invalidar sessoes antes de deletar`() {
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsUsuariosWithRole(roleId)).thenReturn(false)

        val order = mutableListOf<String>()
        whenever(sessionInvalidacaoService.invalidarSessoesDosUsuariosComRole(roleId)).thenAnswer {
            order.add("invalidar")
            Unit
        }
        whenever(roleRepository.deleteById(roleId)).thenAnswer {
            order.add("deletar")
            Unit
        }

        service.execute(roleId, callerSuperuser = false)

        assertThat(order).containsExactly("invalidar", "deletar")
    }
}
