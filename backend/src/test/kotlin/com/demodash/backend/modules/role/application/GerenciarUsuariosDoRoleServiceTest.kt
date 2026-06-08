package com.demodash.backend.modules.role.application

import com.demodash.backend.modules.role.application.impl.GerenciarUsuariosDoRoleService
import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.exception.AutoAtribuicaoRoleException
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("GerenciarUsuariosDoRoleService")
class GerenciarUsuariosDoRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var validarAtribuicaoRoleService: ValidarAtribuicaoRoleUseCase

    @Mock private lateinit var atribuirRoleService: AtribuirRoleUseCase

    @Mock private lateinit var sessionInvalidacaoService: SessionInvalidacaoUseCase

    private lateinit var service: GerenciarUsuariosDoRoleService

    private val roleId = UUID.randomUUID()
    private val callerId = UUID.randomUUID()
    private val usuarioId1 = UUID.randomUUID()
    private val usuarioId2 = UUID.randomUUID()

    private fun usuario(id: UUID) =
        Usuario(
            id = id,
            username = "user_$id",
            email = "$id@example.com",
            passwordHash = "hash",
            superuser = false,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            roleIds = emptySet(),
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )

    @BeforeEach
    fun setUp() {
        service =
            GerenciarUsuariosDoRoleService(
                roleRepository,
                usuarioRepository,
                validarAtribuicaoRoleService,
                atribuirRoleService,
                sessionInvalidacaoService,
            )
    }

    @Test
    @DisplayName("Deve invalidar sessões dos usuários afetados quando há mudança")
    fun `deve invalidar sessoes dos usuarios afetados quando ha mudanca`() {
        // callerId não está nos usuários atuais nem nos novos → sem auto-elevação
        whenever(usuarioRepository.findActiveUsersByRoleId(roleId)).thenReturn(emptyList())
        val afetados = setOf(usuarioId1, usuarioId2)
        val emails = listOf("u1@example.com", "u2@example.com")
        whenever(atribuirRoleService.definirUsuariosDoRole(roleId, setOf(usuarioId1))).thenReturn(afetados)
        whenever(usuarioRepository.findEmailsByIds(afetados)).thenReturn(emails)

        service.atualizarUsuarios(roleId, setOf(usuarioId1), callerSuperuser = false, callerId = callerId)

        verify(sessionInvalidacaoService).invalidarSessoesDosUsuarios(emails)
    }

    @Test
    @DisplayName("Não deve invalidar sessões quando nenhum usuário foi alterado")
    fun `nao deve invalidar sessoes quando nenhum usuario foi alterado`() {
        whenever(usuarioRepository.findActiveUsersByRoleId(roleId)).thenReturn(emptyList())
        whenever(atribuirRoleService.definirUsuariosDoRole(roleId, setOf(usuarioId1))).thenReturn(emptySet())

        service.atualizarUsuarios(roleId, setOf(usuarioId1), callerSuperuser = false, callerId = callerId)

        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuarios(org.mockito.kotlin.any())
        verify(usuarioRepository, never()).findEmailsByIds(org.mockito.kotlin.any())
    }

    @Test
    @DisplayName("Lança AutoAtribuicaoRoleException quando caller tenta se adicionar ao role")
    fun `lanca excecao quando caller se adiciona ao role`() {
        // callerId não está nos atuais, mas está no novo conjunto → auto-inclusão
        whenever(usuarioRepository.findActiveUsersByRoleId(roleId)).thenReturn(emptyList())

        assertThrows<AutoAtribuicaoRoleException> {
            service.atualizarUsuarios(roleId, setOf(callerId, usuarioId1), callerSuperuser = false, callerId = callerId)
        }
    }

    @Test
    @DisplayName("Lança AutoAtribuicaoRoleException quando caller tenta se remover do role")
    fun `lanca excecao quando caller se remove do role`() {
        // callerId está nos atuais, mas não está no novo conjunto → auto-remoção
        whenever(usuarioRepository.findActiveUsersByRoleId(roleId)).thenReturn(listOf(usuario(callerId)))

        assertThrows<AutoAtribuicaoRoleException> {
            service.atualizarUsuarios(roleId, setOf(usuarioId1), callerSuperuser = false, callerId = callerId)
        }
    }

    @Test
    @DisplayName("Não lança exceção quando caller já está no role e permanece (sem mudança de pertinência)")
    fun `nao lanca excecao quando caller ja esta e permanece no role`() {
        // callerId está nos atuais E no novo conjunto → pertinência inalterada → permitido
        whenever(usuarioRepository.findActiveUsersByRoleId(roleId)).thenReturn(listOf(usuario(callerId)))
        whenever(atribuirRoleService.definirUsuariosDoRole(roleId, setOf(callerId, usuarioId1))).thenReturn(emptySet())

        service.atualizarUsuarios(roleId, setOf(callerId, usuarioId1), callerSuperuser = false, callerId = callerId)
    }
}
