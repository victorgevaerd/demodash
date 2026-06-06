package com.demodash.backend.modules.role.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.impl.BuscarRoleService
import com.demodash.backend.modules.role.application.port.BuscarRoleUseCase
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
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("BuscarRoleService")
class BuscarRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    private lateinit var service: BuscarRoleUseCase

    private val permissao = Permission(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false)
    private val roleId = UUID.randomUUID()

    private val roleNormal =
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

    private val roleSistema = roleNormal.copy(sistema = true, nome = "ROOT")

    @BeforeEach
    fun setup() {
        service = BuscarRoleService(roleRepository)
    }

    @Test
    @DisplayName("Deve retornar role não-sistema para qualquer usuário")
    fun `deve retornar role nao sistema para qualquer usuario`() {
        whenever(roleRepository.findById(roleId)).thenReturn(roleNormal)

        val result = service.execute(roleId, superuser = false)

        assertThat(result).isEqualTo(roleNormal)
    }

    @Test
    @DisplayName("Superuser deve ver role de sistema")
    fun `superuser deve ver role de sistema`() {
        whenever(roleRepository.findById(roleId)).thenReturn(roleSistema)

        val result = service.execute(roleId, superuser = true)

        assertThat(result).isEqualTo(roleSistema)
    }

    @Test
    @DisplayName("Não-superuser deve ver role de sistema (atribuição é livre)")
    fun `nao superuser deve ver role de sistema`() {
        whenever(roleRepository.findById(roleId)).thenReturn(roleSistema)

        val result = service.execute(roleId, superuser = false)

        assertThat(result).isEqualTo(roleSistema)
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando role não existe")
    fun `deve lancar ResourceNotFoundException quando role nao existe`() {
        val idInexistente = UUID.randomUUID()
        whenever(roleRepository.findById(idInexistente)).thenReturn(null)

        assertThrows<ResourceNotFoundException> { service.execute(idInexistente, superuser = false) }
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando role não existe mesmo para superuser")
    fun `deve lancar ResourceNotFoundException quando role nao existe mesmo para superuser`() {
        val idInexistente = UUID.randomUUID()
        whenever(roleRepository.findById(idInexistente)).thenReturn(null)

        assertThrows<ResourceNotFoundException> { service.execute(idInexistente, superuser = true) }
    }
}
