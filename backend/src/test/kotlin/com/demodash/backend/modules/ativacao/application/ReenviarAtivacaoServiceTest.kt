package com.demodash.backend.modules.ativacao.application

import com.demodash.backend.modules.ativacao.application.impl.MontarEmailAtivacaoService
import com.demodash.backend.modules.ativacao.application.impl.ReenviarAtivacaoService
import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.ativacao.domain.exception.ReenvioLimitExceededException
import com.demodash.backend.modules.ativacao.domain.exception.UsuarioBloqueadoException
import com.demodash.backend.modules.ativacao.domain.exception.UsuarioJaAtivoException
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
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
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("ReenviarAtivacaoService")
class ReenviarAtivacaoServiceTest {
    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var membroRepository: MembroRepository

    @Mock private lateinit var gerarTokenAtivacaoUseCase: GerarTokenAtivacaoUseCase

    @Mock private lateinit var montarEmailAtivacaoService: MontarEmailAtivacaoService

    @Mock private lateinit var emailSender: EmailSender

    private val now = Instant.parse("2025-06-01T12:00:00Z")
    private val fixedClock = Clock.fixed(now, ZoneId.of("UTC"))
    private val usuarioId = UUID.randomUUID()
    private val membroId = UUID.randomUUID()
    private lateinit var service: ReenviarAtivacaoService

    private val fakeMembro =
        Membro(
            id = membroId,
            email = "inativo@test.com",
            nome = "João da Silva",
            idDeMolay = "12345",
            dataNascimento = LocalDate.of(2005, 1, 1),
            dataIniciacao = LocalDate.of(2021, 3, 15),
            dataElevacao = null,
            createdAt = now,
            updatedAt = now,
        )

    // Pendente de ativação: nunca completou o setup inicial.
    private val usuarioInativo =
        Usuario(
            id = usuarioId,
            username = "membroinativo",
            email = "inativo@test.com",
            passwordHash = "DUMMY",
            pendenteAtivacao = true,
            membroId = membroId,
            createdAt = now,
            updatedAt = now,
        )

    // Conta plenamente ativa (completou ativação).
    private val usuarioAtivo = usuarioInativo.copy(pendenteAtivacao = false)

    // Conta bloqueada por admin (independente de pendenteAtivacao).
    private val usuarioBloqueado = usuarioInativo.copy(bloqueado = true)

    private val emailFake =
        EmailMensagem(para = "inativo@test.com", assunto = "Ative sua conta DeMoDash", corpo = "link")

    @BeforeEach
    fun setUp() {
        TransactionSynchronizationManager.initSynchronization()
        service =
            ReenviarAtivacaoService(
                usuarioRepository,
                membroRepository,
                gerarTokenAtivacaoUseCase,
                montarEmailAtivacaoService,
                emailSender,
                fixedClock,
            )
    }

    @AfterEach
    fun tearDown() {
        TransactionSynchronizationManager.clearSynchronization()
    }

    @Test
    @DisplayName("Usuário já ativo (não-pendente) lança UsuarioJaAtivoException")
    fun `usuario ativo lanca excecao`() {
        whenever(usuarioRepository.findOneByUsername("membroinativo")).thenReturn(usuarioAtivo)

        assertThrows<UsuarioJaAtivoException> { service.execute("membroinativo") }

        verify(gerarTokenAtivacaoUseCase, never()).execute(any())
        verify(emailSender, never()).send(any())
    }

    @Test
    @DisplayName("Usuário bloqueado lança UsuarioBloqueadoException (mesmo se pendente)")
    fun `usuario bloqueado lanca excecao`() {
        whenever(usuarioRepository.findOneByUsername("membroinativo")).thenReturn(usuarioBloqueado)

        assertThrows<UsuarioBloqueadoException> { service.execute("membroinativo") }

        verify(gerarTokenAtivacaoUseCase, never()).execute(any())
        verify(emailSender, never()).send(any())
    }

    @Test
    @DisplayName("Reenvio com sucesso registra email para beforeCommit")
    fun `reenvio com sucesso registra email para beforeCommit`() {
        whenever(usuarioRepository.findOneByUsername("membroinativo")).thenReturn(usuarioInativo)
        whenever(membroRepository.findById(membroId)).thenReturn(fakeMembro)
        whenever(gerarTokenAtivacaoUseCase.execute(usuarioId)).thenReturn("tokenAleatorio")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(emailFake)

        service.execute("membroinativo")

        verify(montarEmailAtivacaoService).montar("João da Silva", "inativo@test.com", "tokenAleatorio")
        verify(emailSender, never()).send(any())

        TransactionSynchronizationManager.getSynchronizations().forEach { it.beforeCommit(false) }
        verify(emailSender).send(emailFake)
    }

    @Test
    @DisplayName("Reenvio sem membro vinculado usa username como fallback")
    fun `reenvio sem membro vinculado usa username`() {
        val usuarioSemMembro = usuarioInativo.copy(membroId = null)
        whenever(usuarioRepository.findOneByUsername("membroinativo")).thenReturn(usuarioSemMembro)
        whenever(gerarTokenAtivacaoUseCase.execute(usuarioId)).thenReturn("token")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(emailFake)

        service.execute("membroinativo")

        verify(montarEmailAtivacaoService).montar("membroinativo", "inativo@test.com", "token")
    }

    @Test
    @DisplayName("4º reenvio na janela de 10 min lança ReenvioLimitExceededException")
    fun `quarto reenvio na janela lanca excecao`() {
        whenever(usuarioRepository.findOneByUsername("membroinativo")).thenReturn(usuarioInativo)
        whenever(membroRepository.findById(membroId)).thenReturn(fakeMembro)
        whenever(gerarTokenAtivacaoUseCase.execute(usuarioId)).thenReturn("token")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(emailFake)

        repeat(3) { service.execute("membroinativo") }

        val ex = assertThrows<ReenvioLimitExceededException> { service.execute("membroinativo") }
        assertThat(ex.errorCode).isEqualTo("REENVIO_LIMITE_EXCEDIDO")
    }

    @Test
    @DisplayName("Falha no emailSender propaga exceção em beforeCommit")
    fun `falha no emailSender propaga excecao em beforeCommit`() {
        whenever(usuarioRepository.findOneByUsername("membroinativo")).thenReturn(usuarioInativo)
        whenever(membroRepository.findById(membroId)).thenReturn(fakeMembro)
        whenever(gerarTokenAtivacaoUseCase.execute(usuarioId)).thenReturn("token")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(emailFake)
        whenever(emailSender.send(any())).thenThrow(RuntimeException("Serviço indisponível"))

        service.execute("membroinativo")
        assertThrows<RuntimeException> {
            TransactionSynchronizationManager.getSynchronizations().forEach { it.beforeCommit(false) }
        }
    }
}
