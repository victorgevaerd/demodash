package com.demodash.backend.modules.usuario.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.impl.ValidarAtribuicaoRoleService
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
@DisplayName("ValidarAtribuicaoRoleService")
class ValidarAtribuicaoRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    private lateinit var service: ValidarAtribuicaoRoleService

    private val permNormal = Permission(UUID.randomUUID(), "USUARIO:LISTAR", sistema = false)
    private val permSistema = Permission(UUID.randomUUID(), "USUARIO:CRIAR", sistema = true)

    private fun role(
        vararg perms: Permission,
        sistema: Boolean = false,
        padrao: Boolean = false,
    ) = Role(UUID.randomUUID(), "Perfil", null, sistema, padrao, perms.toSet(), Instant.now(), Instant.now())

    @BeforeEach
    fun setup() {
        service = ValidarAtribuicaoRoleService(roleRepository)
    }

    @Test
    @DisplayName("Retorna lista vazia quando roleIds está vazio")
    fun `retorna lista vazia quando roleIds vazio`() {
        val resultado = service.validar(emptySet(), superuser = false)
        assertThat(resultado).isEmpty()
    }

    @Test
    @DisplayName("Lança ResourceNotFoundException para role não encontrada")
    fun `lanca excecao para role nao encontrada`() {
        val idInexistente = UUID.randomUUID()
        whenever(roleRepository.findAllByIdIn(setOf(idInexistente))).thenReturn(emptyList())

        assertThrows<ResourceNotFoundException> {
            service.validar(setOf(idInexistente), superuser = false)
        }
    }

    @Test
    @DisplayName("Non-superuser: lança PermissaoSistemaRequerAdminException ao adicionar role com permission-sistema")
    fun `nao-superuser nao pode adicionar role com permissao sistema`() {
        val roleComSistema = role(permSistema)
        whenever(roleRepository.findAllByIdIn(setOf(roleComSistema.id))).thenReturn(listOf(roleComSistema))

        assertThrows<PermissaoSistemaRequerAdminException> {
            service.validar(emptySet(), setOf(roleComSistema.id), superuser = false)
        }
    }

    @Test
    @DisplayName(
        "Non-superuser: lança PermissaoSistemaRequerAdminException ao REMOVER role com permission-sistema (gap de remoção)",
    )
    fun `nao-superuser nao pode remover role com permissao sistema`() {
        val roleComSistema = role(permSistema)
        // Usuário atualmente possui roleComSistema; novo conjunto está vazio (remoção)
        whenever(roleRepository.findAllByIdIn(setOf(roleComSistema.id))).thenReturn(listOf(roleComSistema))

        assertThrows<PermissaoSistemaRequerAdminException> {
            service.validar(
                rolesAtuais = setOf(roleComSistema.id),
                rolesNovas = emptySet(),
                superuser = false,
            )
        }
    }

    @Test
    @DisplayName("Non-superuser: pode atribuir role flagado 'sistema' que NÃO contém permission-sistema")
    fun `nao-superuser pode atribuir role flagado sistema sem permissao sistema`() {
        val roleSistemaFlagSemPermSistema = role(permNormal, sistema = true)
        whenever(roleRepository.findAllByIdIn(setOf(roleSistemaFlagSemPermSistema.id)))
            .thenReturn(listOf(roleSistemaFlagSemPermSistema))

        val resultado = service.validar(setOf(roleSistemaFlagSemPermSistema.id), superuser = false)
        assertThat(resultado).hasSize(1)
    }

    @Test
    @DisplayName("Non-superuser: pode atribuir role sem permissions-sistema")
    fun `nao-superuser pode atribuir role normal`() {
        val roleNormal = role(permNormal)
        whenever(roleRepository.findAllByIdIn(setOf(roleNormal.id))).thenReturn(listOf(roleNormal))

        val resultado = service.validar(setOf(roleNormal.id), superuser = false)
        assertThat(resultado).hasSize(1)
    }

    @Test
    @DisplayName("Non-superuser: pode trocar roles normais (delta apenas com roles não-sistema)")
    fun `nao-superuser pode trocar roles normais`() {
        val roleA = role(permNormal)
        val roleB = role(permNormal)
        // Usuário tem roleA; trocar para roleB — delta = {roleA removido, roleB adicionado}
        whenever(roleRepository.findAllByIdIn(setOf(roleA.id, roleB.id))).thenReturn(listOf(roleA, roleB))

        val resultado =
            service.validar(
                rolesAtuais = setOf(roleA.id),
                rolesNovas = setOf(roleB.id),
                superuser = false,
            )
        assertThat(resultado).hasSize(1).contains(roleB)
    }

    @Test
    @DisplayName("Non-superuser: delta vazio (sem mudança) sempre é permitido")
    fun `delta vazio e permitido para nao-superuser`() {
        val roleNormal = role(permNormal)
        whenever(roleRepository.findAllByIdIn(setOf(roleNormal.id))).thenReturn(listOf(roleNormal))

        val resultado =
            service.validar(
                rolesAtuais = setOf(roleNormal.id),
                rolesNovas = setOf(roleNormal.id),
                superuser = false,
            )
        assertThat(resultado).hasSize(1)
    }

    @Test
    @DisplayName("Superuser: pode adicionar role com permission-sistema")
    fun `superuser pode adicionar role com permissao sistema`() {
        val roleComSistema = role(permSistema)
        whenever(roleRepository.findAllByIdIn(setOf(roleComSistema.id))).thenReturn(listOf(roleComSistema))

        val resultado = service.validar(setOf(roleComSistema.id), superuser = true)
        assertThat(resultado).hasSize(1)
    }

    @Test
    @DisplayName("Superuser: pode remover role com permission-sistema")
    fun `superuser pode remover role com permissao sistema`() {
        val roleComSistema = role(permSistema)
        whenever(roleRepository.findAllByIdIn(setOf(roleComSistema.id))).thenReturn(listOf(roleComSistema))

        val resultado =
            service.validar(
                rolesAtuais = setOf(roleComSistema.id),
                rolesNovas = emptySet(),
                superuser = true,
            )
        assertThat(resultado).isEmpty()
    }
}
