package com.demodash.backend.modules.role.application

import com.demodash.backend.modules.role.application.impl.GerenciarUsuariosDoRoleService
import com.demodash.backend.modules.role.application.impl.SessionInvalidacaoService
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.impl.AtribuirRoleService
import com.demodash.backend.modules.usuario.application.impl.ValidarAtribuicaoRoleService
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("GerenciarUsuariosDoRoleService")
class GerenciarUsuariosDoRoleServiceTest {
    @Mock private lateinit var roleRepository: RoleRepository

    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var validarAtribuicaoRoleService: ValidarAtribuicaoRoleService

    @Mock private lateinit var atribuirRoleService: AtribuirRoleService

    @Mock private lateinit var sessionInvalidacaoService: SessionInvalidacaoService

    private lateinit var service: GerenciarUsuariosDoRoleService

    private val roleId = UUID.randomUUID()
    private val usuarioId1 = UUID.randomUUID()
    private val usuarioId2 = UUID.randomUUID()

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
        val afetados = setOf(usuarioId1, usuarioId2)
        val emails = listOf("u1@example.com", "u2@example.com")
        whenever(atribuirRoleService.definirUsuariosDoRole(roleId, setOf(usuarioId1))).thenReturn(afetados)
        whenever(usuarioRepository.findEmailsByIds(afetados)).thenReturn(emails)

        service.atualizarUsuarios(roleId, setOf(usuarioId1), callerSuperuser = false)

        verify(sessionInvalidacaoService).invalidarSessoesDosUsuarios(emails)
    }

    @Test
    @DisplayName("Não deve invalidar sessões quando nenhum usuário foi alterado")
    fun `nao deve invalidar sessoes quando nenhum usuario foi alterado`() {
        whenever(atribuirRoleService.definirUsuariosDoRole(roleId, setOf(usuarioId1))).thenReturn(emptySet())

        service.atualizarUsuarios(roleId, setOf(usuarioId1), callerSuperuser = false)

        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuarios(org.mockito.kotlin.any())
        verify(usuarioRepository, never()).findEmailsByIds(org.mockito.kotlin.any())
    }
}
