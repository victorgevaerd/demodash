package com.demodash.backend.modules.role.application

import com.demodash.backend.modules.role.application.impl.ListarRolesService
import com.demodash.backend.modules.role.application.port.ListarRolesUseCase
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("ListarRolesService")
class ListarRolesServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    private lateinit var service: ListarRolesUseCase

    private val permissao = Permission(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false)
    private val pageable = PageRequest.of(0, 10)

    private val roleNormal =
        Role(
            id = UUID.randomUUID(),
            nome = "Secretário",
            descricao = null,
            sistema = false,
            padrao = false,
            permissions = setOf(permissao),
            createdAt = Instant.parse("2025-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
        )

    private val roleSistema =
        Role(
            id = UUID.randomUUID(),
            nome = "ROOT",
            descricao = "Perfil de sistema",
            sistema = true,
            padrao = false,
            permissions = setOf(permissao),
            createdAt = Instant.parse("2025-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
        )

    @BeforeEach
    fun setup() {
        service = ListarRolesService(roleRepository)
    }

    @Test
    @DisplayName("Superuser deve ver todos os roles (incluindo sistema)")
    fun `superuser deve ver todos os roles incluindo sistema`() {
        val page = PageImpl(listOf(roleNormal, roleSistema), pageable, 2)
        whenever(roleRepository.findAll(pageable)).thenReturn(page)

        val result = service.execute(superuser = true, pageable = pageable)

        assertThat(result.content).containsExactly(roleNormal, roleSistema)
        verify(roleRepository).findAll(pageable)
    }

    @Test
    @DisplayName("Não-superuser deve ver todos os roles incluindo sistema (atribuição livre)")
    fun `nao superuser deve ver todos os roles incluindo sistema`() {
        val page = PageImpl(listOf(roleNormal, roleSistema), pageable, 2)
        whenever(roleRepository.findAll(pageable)).thenReturn(page)

        val result = service.execute(superuser = false, pageable = pageable)

        assertThat(result.content).containsExactly(roleNormal, roleSistema)
        verify(roleRepository).findAll(pageable)
    }

    @Test
    @DisplayName("Deve retornar página vazia quando não há roles")
    fun `deve retornar pagina vazia quando nao ha roles`() {
        val emptyPage = PageImpl<Role>(emptyList(), pageable, 0)
        whenever(roleRepository.findAll(pageable)).thenReturn(emptyPage)

        val result = service.execute(superuser = false, pageable = pageable)

        assertThat(result.content).isEmpty()
        assertThat(result.totalElements).isZero()
    }
}
