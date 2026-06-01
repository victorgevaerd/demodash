package com.demodash.backend.modules.role.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.impl.CriarRoleService
import com.demodash.backend.modules.role.application.impl.PermissionResolver
import com.demodash.backend.modules.role.application.port.CriarRoleUseCase
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.exception.RoleNomeDuplicadoException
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
import org.mockito.kotlin.argThat
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("CriarRoleService")
class CriarRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    @Mock private lateinit var permissionResolver: PermissionResolver

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: CriarRoleUseCase

    private val permissaoNormal = Permission(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false)
    private val permissaoSistema = Permission(id = UUID.randomUUID(), nome = "ROLE:CRIAR", sistema = true)

    @BeforeEach
    fun setup() {
        service = CriarRoleService(roleRepository, permissionResolver, fixedClock)
    }

    @Test
    @DisplayName("Deve criar role com sucesso para usuário comum com permissão normal")
    fun `deve criar role com sucesso para usuario comum com permissao normal`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "Secretário",
                descricao = "Perfil de secretaria",
                permissionIds = setOf(permissaoNormal.id),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("Secretário")).thenReturn(false)
        whenever(permissionResolver.resolve(setOf(permissaoNormal.id), false)).thenReturn(listOf(permissaoNormal))
        whenever(roleRepository.save(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(command, superuser = false)

        assertThat(result.nome).isEqualTo("Secretário")
        assertThat(result.descricao).isEqualTo("Perfil de secretaria")
        assertThat(result.sistema).isFalse()
        assertThat(result.permissions).containsExactly(permissaoNormal)
        verify(roleRepository).save(argThat { nome == "Secretário" && !sistema })
    }

    @Test
    @DisplayName("Deve lançar RoleNomeDuplicadoException quando nome já existe")
    fun `deve lancar RoleNomeDuplicadoException quando nome ja existe`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "Duplicado",
                descricao = null,
                permissionIds = setOf(permissaoNormal.id),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("Duplicado")).thenReturn(true)

        assertThrows<RoleNomeDuplicadoException> { service.execute(command, superuser = false) }

        verify(roleRepository, never()).save(any())
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando permission não existe")
    fun `deve lancar ResourceNotFoundException quando permission nao existe`() {
        val idInexistente = UUID.randomUUID()
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "Teste",
                descricao = null,
                permissionIds = setOf(idInexistente),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("Teste")).thenReturn(false)
        whenever(permissionResolver.resolve(setOf(idInexistente), false))
            .thenThrow(ResourceNotFoundException("Permissão", idInexistente.toString()))

        assertThrows<ResourceNotFoundException> { service.execute(command, superuser = false) }

        verify(roleRepository, never()).save(any())
    }

    @Test
    @DisplayName(
        "Deve lançar PermissaoSistemaRequerAdminException quando usuário comum tenta usar permissão de sistema",
    )
    fun `deve lancar PermissaoSistemaRequerAdminException quando usuario comum tenta usar permissao de sistema`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "Teste",
                descricao = null,
                permissionIds = setOf(permissaoSistema.id),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("Teste")).thenReturn(false)
        whenever(permissionResolver.resolve(setOf(permissaoSistema.id), false))
            .thenThrow(PermissaoSistemaRequerAdminException())

        assertThrows<PermissaoSistemaRequerAdminException> { service.execute(command, superuser = false) }

        verify(roleRepository, never()).save(any())
    }

    @Test
    @DisplayName("Superuser deve poder criar role com permissão de sistema")
    fun `superuser deve poder criar role com permissao de sistema`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "Admin",
                descricao = null,
                permissionIds = setOf(permissaoSistema.id),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("Admin")).thenReturn(false)
        whenever(permissionResolver.resolve(setOf(permissaoSistema.id), true)).thenReturn(listOf(permissaoSistema))
        whenever(roleRepository.save(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(command, superuser = true)

        assertThat(result.permissions).containsExactly(permissaoSistema)
    }

    @Test
    @DisplayName("Superuser deve criar role com sistema=true")
    fun `superuser deve criar role com sistema true`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "ROOT",
                descricao = null,
                sistema = true,
                permissionIds = setOf(permissaoSistema.id),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("ROOT")).thenReturn(false)
        whenever(permissionResolver.resolve(setOf(permissaoSistema.id), true)).thenReturn(listOf(permissaoSistema))
        whenever(roleRepository.save(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(command, superuser = true)

        assertThat(result.sistema).isTrue()
        verify(roleRepository).save(argThat { sistema })
    }

    @Test
    @DisplayName("Deve lançar RoleSistemaRequerAdminException quando non-superuser tenta criar role sistema")
    fun `deve lancar RoleSistemaRequerAdminException quando non-superuser tenta criar role sistema`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "ROOT",
                descricao = null,
                sistema = true,
                permissionIds = setOf(permissaoNormal.id),
            )

        assertThrows<RoleSistemaRequerAdminException> { service.execute(command, superuser = false) }

        verify(roleRepository, never()).save(any())
    }

    @Test
    @DisplayName("Non-superuser deve criar role normal com sistema=false (default)")
    fun `non superuser deve criar role normal com sistema false`() {
        val command =
            CriarRoleUseCase.CriarRoleCommand(
                nome = "Secretário",
                descricao = null,
                permissionIds = setOf(permissaoNormal.id),
            )
        whenever(roleRepository.existsByNomeIgnoreCase("Secretário")).thenReturn(false)
        whenever(permissionResolver.resolve(setOf(permissaoNormal.id), false)).thenReturn(listOf(permissaoNormal))
        whenever(roleRepository.save(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(command, superuser = false)

        assertThat(result.sistema).isFalse()
    }
}
