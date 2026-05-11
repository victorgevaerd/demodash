package com.demodash.backend.modules.role.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.impl.RoleResolver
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
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("RoleResolver")
class RoleResolverTest {
    @Mock private lateinit var roleRepository: RoleRepository

    private lateinit var resolver: RoleResolver

    private val now = Instant.parse("2025-06-01T12:00:00Z")
    private val roleNormal =
        Role(
            id = UUID.randomUUID(),
            nome = "Tesoureiro",
            descricao = null,
            sistema = false,
            permissions = emptySet(),
            createdAt = now,
            updatedAt = now,
        )
    private val roleSistema =
        Role(
            id = UUID.randomUUID(),
            nome = "ROOT",
            descricao = null,
            sistema = true,
            permissions =
                setOf(
                    Permission(id = UUID.randomUUID(), nome = "USUARIO:CRIAR", sistema = true),
                ),
            createdAt = now,
            updatedAt = now,
        )

    @BeforeEach
    fun setUp() {
        resolver = RoleResolver(roleRepository)
    }

    @Test
    @DisplayName("Deve retornar roles quando todos os IDs existem e nenhum é sistema")
    fun `deve retornar roles para non-superuser sem roles sistema`() {
        whenever(roleRepository.findAllByIdIn(setOf(roleNormal.id))).thenReturn(listOf(roleNormal))

        val result = resolver.resolve(setOf(roleNormal.id), superuser = false)

        assertThat(result).containsExactly(roleNormal)
    }

    @Test
    @DisplayName("Deve retornar roles para superuser mesmo com roles de sistema")
    fun `deve retornar roles para superuser com role sistema`() {
        whenever(roleRepository.findAllByIdIn(setOf(roleSistema.id))).thenReturn(listOf(roleSistema))

        val result = resolver.resolve(setOf(roleSistema.id), superuser = true)

        assertThat(result).containsExactly(roleSistema)
    }

    @Test
    @DisplayName("Deve lançar RoleSistemaRequerAdminException para non-superuser com role de sistema")
    fun `deve lancar RoleSistemaRequerAdminException para non-superuser com role sistema`() {
        whenever(roleRepository.findAllByIdIn(setOf(roleSistema.id))).thenReturn(listOf(roleSistema))

        assertThrows<RoleSistemaRequerAdminException> {
            resolver.resolve(setOf(roleSistema.id), superuser = false)
        }
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException para roleId inexistente")
    fun `deve lancar ResourceNotFoundException para roleId inexistente`() {
        val idInexistente = UUID.randomUUID()
        whenever(roleRepository.findAllByIdIn(setOf(idInexistente))).thenReturn(emptyList())

        assertThrows<ResourceNotFoundException> {
            resolver.resolve(setOf(idInexistente), superuser = false)
        }
    }

    @Test
    @DisplayName("Deve retornar lista vazia para conjunto de IDs vazio")
    fun `deve retornar lista vazia para conjunto vazio`() {
        whenever(roleRepository.findAllByIdIn(emptySet())).thenReturn(emptyList())

        val result = resolver.resolve(emptySet(), superuser = false)

        assertThat(result).isEmpty()
    }
}
