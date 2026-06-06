package com.demodash.backend.modules.role.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.impl.EditarRoleService
import com.demodash.backend.modules.role.application.impl.PermissionResolver
import com.demodash.backend.modules.role.application.port.EditarRoleUseCase
import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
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
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("EditarRoleService")
class EditarRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    @Mock private lateinit var permissionResolver: PermissionResolver

    @Mock private lateinit var sessionInvalidacaoService: SessionInvalidacaoUseCase

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: EditarRoleUseCase

    private val permissaoNormal = Permission(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false)
    private val permissaoSistema = Permission(id = UUID.randomUUID(), nome = "ROLE:CRIAR", sistema = true)
    private val roleId = UUID.randomUUID()

    private val roleExistente =
        Role(
            id = roleId,
            nome = "Secretário",
            descricao = null,
            sistema = false,
            padrao = false,
            permissions = setOf(permissaoNormal),
            createdAt = Instant.parse("2025-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
        )

    @BeforeEach
    fun setup() {
        service = EditarRoleService(roleRepository, permissionResolver, sessionInvalidacaoService, fixedClock)
    }

    @Test
    @DisplayName("Deve editar role com sucesso")
    fun `deve editar role com sucesso`() {
        val novaPermissao = Permission(id = UUID.randomUUID(), nome = "USUARIO:CRIAR", sistema = false)
        val command =
            EditarRoleUseCase.EditarRoleCommand(
                nome = "Novo Nome",
                descricao = "Nova descrição",
                permissionIds = setOf(novaPermissao.id),
            )
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsByNomeIgnoreCaseAndIdNot("Novo Nome", roleId)).thenReturn(false)
        // roleExistente.permissions = {permissaoNormal (sistema=false)} → sistemaAtuaisIds = emptySet
        whenever(permissionResolver.resolveParaEdicao(setOf(novaPermissao.id), false, emptySet())).thenReturn(
            listOf(novaPermissao),
        )
        whenever(roleRepository.update(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(roleId, command, superuser = false)

        assertThat(result.nome).isEqualTo("Novo Nome")
        assertThat(result.descricao).isEqualTo("Nova descrição")
        assertThat(result.permissions).containsExactly(novaPermissao)
        assertThat(result.updatedAt).isEqualTo(Instant.parse("2025-06-01T12:00:00Z"))
        verify(sessionInvalidacaoService).invalidarSessoesDosUsuariosComRole(roleId)
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando role não existe")
    fun `deve lancar ResourceNotFoundException quando role nao existe`() {
        val command = EditarRoleUseCase.EditarRoleCommand("Nome", null, setOf())
        whenever(roleRepository.findById(roleId)).thenReturn(null)

        assertThrows<ResourceNotFoundException> { service.execute(roleId, command, superuser = false) }

        verify(roleRepository, never()).update(any())
        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuariosComRole(any())
    }

    @Test
    @DisplayName("Deve lançar RoleSistemaRequerAdminException quando non-superuser tenta editar role de sistema")
    fun `deve lancar RoleSistemaRequerAdminException quando non superuser tenta editar role de sistema`() {
        val roleSistema = roleExistente.copy(sistema = true, nome = "ROOT")
        val command = EditarRoleUseCase.EditarRoleCommand("ROOT", null, setOf(permissaoNormal.id))
        whenever(roleRepository.findById(roleId)).thenReturn(roleSistema)

        assertThrows<RoleSistemaRequerAdminException> { service.execute(roleId, command, superuser = false) }

        verify(roleRepository, never()).update(any())
    }

    @Test
    @DisplayName("Superuser deve editar role de sistema com sucesso")
    fun `superuser deve editar role de sistema com sucesso`() {
        val roleSistema = roleExistente.copy(sistema = true, nome = "ROOT")
        val command = EditarRoleUseCase.EditarRoleCommand("ROOT Editado", null, setOf(permissaoNormal.id))
        whenever(roleRepository.findById(roleId)).thenReturn(roleSistema)
        whenever(roleRepository.existsByNomeIgnoreCaseAndIdNot("ROOT Editado", roleId)).thenReturn(false)
        whenever(permissionResolver.resolveParaEdicao(setOf(permissaoNormal.id), true, emptySet())).thenReturn(
            listOf(permissaoNormal),
        )
        whenever(roleRepository.update(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(roleId, command, superuser = true)

        assertThat(result.nome).isEqualTo("ROOT Editado")
        assertThat(result.sistema).isTrue()
    }

    @Test
    @DisplayName("Flag sistema deve ser ignorado em edição (mantém valor original)")
    fun `flag sistema deve ser ignorado em edicao`() {
        val command = EditarRoleUseCase.EditarRoleCommand("Secretário", null, setOf(permissaoNormal.id))
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsByNomeIgnoreCaseAndIdNot("Secretário", roleId)).thenReturn(false)
        whenever(permissionResolver.resolveParaEdicao(setOf(permissaoNormal.id), true, emptySet())).thenReturn(
            listOf(permissaoNormal),
        )
        whenever(roleRepository.update(any())).thenAnswer { it.getArgument(0) as Role }

        val result = service.execute(roleId, command, superuser = true)

        assertThat(result.sistema).isEqualTo(roleExistente.sistema)
    }

    @Test
    @DisplayName("Deve lançar RoleNomeDuplicadoException quando nome já existe em outro role")
    fun `deve lancar RoleNomeDuplicadoException quando nome ja existe em outro role`() {
        val command = EditarRoleUseCase.EditarRoleCommand("Duplicado", null, setOf(permissaoNormal.id))
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsByNomeIgnoreCaseAndIdNot("Duplicado", roleId)).thenReturn(true)

        assertThrows<RoleNomeDuplicadoException> { service.execute(roleId, command, superuser = false) }

        verify(roleRepository, never()).update(any())
    }

    @Test
    @DisplayName(
        "Deve lançar PermissaoSistemaRequerAdminException quando usuário comum tenta adicionar permissão de sistema",
    )
    fun `deve lancar PermissaoSistemaRequerAdminException quando usuario comum tenta usar permissao de sistema`() {
        // roleExistente tem apenas permissaoNormal (sistema=false) → sistemaAtuaisIds = emptySet
        // command tenta incluir permissaoSistema → conjunto de sistema solicitado ≠ emptySet → lança exceção
        val command =
            EditarRoleUseCase.EditarRoleCommand(
                nome = "Secretário",
                descricao = null,
                permissionIds = setOf(permissaoSistema.id),
            )
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsByNomeIgnoreCaseAndIdNot("Secretário", roleId)).thenReturn(false)
        whenever(permissionResolver.resolveParaEdicao(setOf(permissaoSistema.id), false, emptySet()))
            .thenThrow(PermissaoSistemaRequerAdminException())

        assertThrows<PermissaoSistemaRequerAdminException> { service.execute(roleId, command, superuser = false) }

        verify(roleRepository, never()).update(any())
        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuariosComRole(any())
    }

    @Test
    @DisplayName("Deve invalidar sessões somente após salvar a edição")
    fun `deve invalidar sessoes somente apos salvar a edicao`() {
        val command =
            EditarRoleUseCase.EditarRoleCommand(
                nome = "Secretário",
                descricao = null,
                permissionIds = setOf(permissaoNormal.id),
            )
        whenever(roleRepository.findById(roleId)).thenReturn(roleExistente)
        whenever(roleRepository.existsByNomeIgnoreCaseAndIdNot("Secretário", roleId)).thenReturn(false)
        whenever(permissionResolver.resolveParaEdicao(setOf(permissaoNormal.id), false, emptySet())).thenReturn(
            listOf(permissaoNormal),
        )

        val order = mutableListOf<String>()
        whenever(roleRepository.update(any())).thenAnswer {
            order.add("update")
            it.getArgument(0) as Role
        }
        whenever(sessionInvalidacaoService.invalidarSessoesDosUsuariosComRole(roleId)).thenAnswer {
            order.add("invalidar")
            Unit
        }

        service.execute(roleId, command, superuser = false)

        assertThat(order).containsExactly("update", "invalidar")
    }
}
