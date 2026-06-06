package com.demodash.backend.modules.reset_senha.application

import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.reset_senha.application.impl.GerarTokenResetSenhaService
import com.demodash.backend.modules.reset_senha.application.impl.MontarEmailResetSenhaService
import com.demodash.backend.modules.reset_senha.application.impl.SolicitarResetSenhaService
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.junit.jupiter.api.AfterEach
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
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("SolicitarResetSenhaService")
class SolicitarResetSenhaServiceTest {
    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var gerarTokenResetSenhaService: GerarTokenResetSenhaService

    @Mock private lateinit var montarEmailResetSenhaService: MontarEmailResetSenhaService

    @Mock private lateinit var emailSender: EmailSender

    private val now = Instant.parse("2025-06-01T12:00:00Z")
    private val usuarioId = UUID.randomUUID()
    private lateinit var service: SolicitarResetSenhaService

    private val usuarioAtivo =
        Usuario(
            id = usuarioId,
            username = "membro",
            email = "membro@test.com",
            passwordHash = "HASH",
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            createdAt = now,
            updatedAt = now,
        )

    private val emailFake =
        EmailMensagem(para = "membro@test.com", assunto = "Reset de senha DeMoDash", corpo = "link")

    @BeforeEach
    fun setUp() {
        TransactionSynchronizationManager.initSynchronization()
        service =
            SolicitarResetSenhaService(
                usuarioRepository,
                gerarTokenResetSenhaService,
                montarEmailResetSenhaService,
                emailSender,
            )
    }

    @AfterEach
    fun tearDown() {
        TransactionSynchronizationManager.clearSynchronization()
    }

    @Test
    @DisplayName("Usuário não encontrado retorna silenciosamente (anti-enumeração)")
    fun `usuario nao encontrado retorna silenciosamente`() {
        whenever(usuarioRepository.findByUsername("nao-existe")).thenReturn(null)

        service.execute("nao-existe")

        verify(gerarTokenResetSenhaService, never()).execute(any())
        verify(emailSender, never()).send(any())
    }

    @Test
    @DisplayName("Usuário inativo retorna silenciosamente (anti-enumeração)")
    fun `usuario inativo retorna silenciosamente`() {
        val usuarioInativo = usuarioAtivo.copy(bloqueado = true)
        whenever(usuarioRepository.findByUsername("membro")).thenReturn(usuarioInativo)

        service.execute("membro")

        verify(gerarTokenResetSenhaService, never()).execute(any())
        verify(emailSender, never()).send(any())
    }

    @Test
    @DisplayName("Usuário ativo: gera token e registra email para beforeCommit")
    fun `usuario ativo gera token e registra email para beforeCommit`() {
        whenever(usuarioRepository.findByUsername("membro")).thenReturn(usuarioAtivo)
        whenever(gerarTokenResetSenhaService.execute(usuarioId)).thenReturn("tokenClaro")
        whenever(montarEmailResetSenhaService.montar(any(), any(), any())).thenReturn(emailFake)

        service.execute("membro")

        verify(gerarTokenResetSenhaService).execute(usuarioId)
        verify(montarEmailResetSenhaService).montar("membro", "membro@test.com", "tokenClaro")
        verify(emailSender, never()).send(any())

        TransactionSynchronizationManager.getSynchronizations().forEach { it.beforeCommit(false) }
        verify(emailSender).send(emailFake)
    }

    @Test
    @DisplayName("Falha no emailSender propaga exceção em beforeCommit")
    fun `falha no emailSender propaga excecao em beforeCommit`() {
        whenever(usuarioRepository.findByUsername("membro")).thenReturn(usuarioAtivo)
        whenever(gerarTokenResetSenhaService.execute(usuarioId)).thenReturn("tokenClaro")
        whenever(montarEmailResetSenhaService.montar(any(), any(), any())).thenReturn(emailFake)
        whenever(emailSender.send(any())).thenThrow(RuntimeException("Serviço indisponível"))

        service.execute("membro")
        assertThrows<RuntimeException> {
            TransactionSynchronizationManager.getSynchronizations().forEach { it.beforeCommit(false) }
        }
    }
}
