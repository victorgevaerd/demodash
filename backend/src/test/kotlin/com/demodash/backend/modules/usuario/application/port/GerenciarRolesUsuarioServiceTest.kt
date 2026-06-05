package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.impl.GerenciarRolesUsuarioService
import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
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
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("GerenciarRolesUsuarioService")
class GerenciarRolesUsuarioServiceTest {
    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var roleRepository: RoleRepository

    @Mock private lateinit var validarAtribuicaoRoleService: ValidarAtribuicaoRoleUseCase

    @Mock private lateinit var atribuirRoleService: AtribuirRoleUseCase

    @Mock private lateinit var sessionInvalidacaoService: SessionInvalidacaoUseCase

    private lateinit var service: GerenciarRolesUsuarioService

    private val usuarioEmail = "usuario@example.com"
    private val usuarioUsername = "usuario"
    private val roleId = UUID.randomUUID()

    private val usuario =
        Usuario(
            id = UUID.randomUUID(),
            username = usuarioUsername,
            email = usuarioEmail,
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
            GerenciarRolesUsuarioService(
                usuarioRepository,
                roleRepository,
                validarAtribuicaoRoleService,
                atribuirRoleService,
                sessionInvalidacaoService,
            )
    }

    @Test
    @DisplayName("Deve invalidar sessões do usuário quando perfis são alterados")
    fun `deve invalidar sessoes quando perfis sao alterados`() {
        whenever(usuarioRepository.findOneByUsername(usuarioUsername)).thenReturn(usuario)
        whenever(atribuirRoleService.atribuirRoles(usuario.id, setOf(roleId))).thenReturn(true)

        service.atualizarRoles(usuarioUsername, setOf(roleId), callerSuperuser = false, callerId = UUID.randomUUID())

        verify(sessionInvalidacaoService).invalidarSessoesDosUsuarios(listOf(usuarioEmail))
    }

    @Test
    @DisplayName("Não deve invalidar sessões quando nenhum perfil foi alterado")
    fun `nao deve invalidar sessoes quando nenhum perfil foi alterado`() {
        whenever(usuarioRepository.findOneByUsername(usuarioUsername)).thenReturn(usuario)
        whenever(atribuirRoleService.atribuirRoles(usuario.id, setOf(roleId))).thenReturn(false)

        service.atualizarRoles(usuarioUsername, setOf(roleId), callerSuperuser = false, callerId = UUID.randomUUID())

        verify(sessionInvalidacaoService, never()).invalidarSessoesDosUsuarios(org.mockito.kotlin.any())
    }
}
