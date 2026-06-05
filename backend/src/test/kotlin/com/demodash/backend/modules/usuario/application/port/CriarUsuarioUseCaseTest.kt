package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.ativacao.application.impl.MontarEmailAtivacaoService
import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.email.application.EmailDispatcher
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.impl.CriarUsuarioService
import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("CriarUsuarioService")
class CriarUsuarioUseCaseTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    @Mock
    private lateinit var membroRepository: MembroRepository

    @Mock
    private lateinit var roleRepository: RoleRepository

    @Mock
    private lateinit var validarAtribuicaoRoleService: ValidarAtribuicaoRoleUseCase

    @Mock
    private lateinit var atribuirRoleService: AtribuirRoleUseCase

    @Mock
    private lateinit var gerarTokenAtivacaoUseCase: GerarTokenAtivacaoUseCase

    @Mock
    private lateinit var montarEmailAtivacaoService: MontarEmailAtivacaoService

    @Mock
    private lateinit var emailDispatcher: EmailDispatcher

    @Mock
    private lateinit var passwordEncoderPort: PasswordEncoderPort

    private val fakeInstant = Instant.parse("2025-01-01T10:00:00Z")
    private val fixedClock = Clock.fixed(fakeInstant, ZoneId.of("UTC"))
    private val roleId = UUID.randomUUID()
    private val fakeRole =
        Role(
            id = roleId,
            nome = "Tesoureiro",
            descricao = null,
            sistema = false,
            padrao = false,
            permissions = emptySet(),
            createdAt = fakeInstant,
            updatedAt = fakeInstant,
        )
    private val fakeEmail =
        EmailMensagem(para = "membro@test.com", assunto = "Ative sua conta DeMoDash", corpo = "link...")

    private lateinit var service: CriarUsuarioService

    @BeforeEach
    fun setup() {
        TransactionSynchronizationManager.initSynchronization()
        service =
            CriarUsuarioService(
                usuarioRepository,
                membroRepository,
                roleRepository,
                validarAtribuicaoRoleService,
                atribuirRoleService,
                gerarTokenAtivacaoUseCase,
                montarEmailAtivacaoService,
                emailDispatcher,
                passwordEncoderPort,
                fixedClock,
            )
    }

    @AfterEach
    fun cleanup() {
        TransactionSynchronizationManager.clearSynchronization()
    }

    private fun buildCommand(
        username: String = "novousuario",
        email: String = "novo@test.com",
        nome: String = "Novo Usuário",
        idDeMolay: String = "1234567890",
        dataNascimento: LocalDate = LocalDate.of(2000, 1, 1),
        dataIniciacao: LocalDate = LocalDate.of(2018, 6, 1),
        dataElevacao: LocalDate? = null,
        roleIds: Set<UUID> = setOf(roleId),
        callerSuperuser: Boolean = true,
        callerPodeAtribuirRole: Boolean = true,
    ) = CriarUsuarioUseCase.CriarUsuarioCommand(
        username = username,
        email = email,
        nome = nome,
        idDeMolay = idDeMolay,
        dataNascimento = dataNascimento,
        dataIniciacao = dataIniciacao,
        dataElevacao = dataElevacao,
        roleIds = roleIds,
        callerSuperuser = callerSuperuser,
        callerPodeAtribuirRole = callerPodeAtribuirRole,
    )

    @Test
    @DisplayName("Deve criar membro, usuário e registrar email para afterCommit com sucesso")
    fun `deve criar usuario completo com sucesso`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(command.username)).thenReturn(null)
        whenever(membroRepository.existsByEmail(command.email)).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay(command.idDeMolay)).thenReturn(false)
        whenever(membroRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH-DUMMY")
        whenever(usuarioRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(gerarTokenAtivacaoUseCase.execute(any())).thenReturn("token-claro")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(fakeEmail)

        val resultado = service.execute(command)

        assertThat(resultado.username).isEqualTo("novousuario")
        assertThat(resultado.ativo).isFalse()
        assertThat(resultado.superuser).isFalse()
        assertThat(resultado.deveAlterarSenha).isFalse()
        assertThat(resultado.membroId).isNotNull()
        verify(atribuirRoleService).atribuirRoles(any(), any())
        verify(gerarTokenAtivacaoUseCase).execute(any())
        verify(emailDispatcher, never()).dispatch(any())

        TransactionSynchronizationManager.getSynchronizations().forEach { it.afterCommit() }
        verify(emailDispatcher).dispatch(fakeEmail)
    }

    @Test
    @DisplayName("dispatch é chamado em afterCommit (fire-and-forget — falha tratada no EmailDispatcher)")
    fun `dispatch e chamado em afterCommit`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail(any())).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay(any())).thenReturn(false)
        whenever(membroRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH-DUMMY")
        whenever(usuarioRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(gerarTokenAtivacaoUseCase.execute(any())).thenReturn("token-claro")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(fakeEmail)

        val resultado = service.execute(command)
        assertThat(resultado).isNotNull()

        TransactionSynchronizationManager.getSynchronizations().forEach { sync ->
            assertDoesNotThrow { sync.afterCommit() }
        }
        verify(emailDispatcher).dispatch(fakeEmail)
    }

    @Test
    @DisplayName("Deve lançar ConflictException se username já existir")
    fun `deve lancar ConflictException se username ja existir`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        val existente =
            com.demodash.backend.modules.usuario.domain.model.Usuario(
                id = UUID.randomUUID(),
                username = "novousuario",
                email = "existente@test.com",
                passwordHash = "hash",
                createdAt = fakeInstant,
                updatedAt = fakeInstant,
            )
        whenever(usuarioRepository.findByUsername("novousuario")).thenReturn(existente)

        val ex = assertThrows<ConflictException> { service.execute(command) }
        assertThat(ex.message).contains("novousuario")

        verify(membroRepository, never()).save(any())
        verify(usuarioRepository, never()).save(any())
        verify(emailDispatcher, never()).dispatch(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se email do membro já estiver em uso")
    fun `deve lancar ConflictException se email ja estiver em uso`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail("novo@test.com")).thenReturn(true)

        val ex = assertThrows<ConflictException> { service.execute(command) }
        assertThat(ex.message).contains("novo@test.com")

        verify(usuarioRepository, never()).save(any())
        verify(emailDispatcher, never()).dispatch(any())
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException se roleId não existir")
    fun `deve lancar ResourceNotFoundException se roleId nao existir`() {
        val idInexistente = UUID.randomUUID()
        val command = buildCommand(roleIds = setOf(idInexistente))
        whenever(validarAtribuicaoRoleService.validar(any(), any()))
            .thenThrow(ResourceNotFoundException("Perfil", idInexistente.toString()))

        assertThrows<ResourceNotFoundException> { service.execute(command) }

        verify(usuarioRepository, never()).save(any())
        verify(membroRepository, never()).save(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se ID DeMolay já estiver em uso")
    fun `deve lancar ConflictException se idDeMolay ja estiver em uso`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail(any())).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay("1234567890")).thenReturn(true)

        val ex = assertThrows<ConflictException> { service.execute(command) }
        assertThat(ex.message).contains("1234567890")

        verify(usuarioRepository, never()).save(any())
        verify(emailDispatcher, never()).dispatch(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se membroRepository.save lançar DataIntegrityViolationException (race)")
    fun `deve lancar ConflictException quando membro save falha por race condition`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail(any())).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay(any())).thenReturn(false)
        whenever(membroRepository.save(any())).thenThrow(DataIntegrityViolationException("unique constraint"))

        assertThrows<ConflictException> { service.execute(command) }

        verify(usuarioRepository, never()).save(any())
        verify(emailDispatcher, never()).dispatch(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se usuarioRepository.save lançar DataIntegrityViolationException")
    fun `deve lancar ConflictException quando usuario save falha por race condition`() {
        val command = buildCommand()
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail(any())).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay(any())).thenReturn(false)
        whenever(membroRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH-DUMMY")
        whenever(usuarioRepository.save(any())).thenThrow(DataIntegrityViolationException("unique constraint"))

        assertThrows<ConflictException> { service.execute(command) }

        verify(emailDispatcher, never()).dispatch(any())
    }

    @Test
    @DisplayName("Caller com ATRIBUIR_ROLE usa roleIds do payload")
    fun `caller com atribuir role usa roleIds do payload`() {
        val command = buildCommand(callerPodeAtribuirRole = true)
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail(any())).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay(any())).thenReturn(false)
        whenever(membroRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH-DUMMY")
        whenever(usuarioRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(gerarTokenAtivacaoUseCase.execute(any())).thenReturn("token-claro")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(fakeEmail)

        service.execute(command)

        verify(atribuirRoleService).atribuirRoles(any(), org.mockito.kotlin.eq(setOf(roleId)))
        verify(roleRepository, never()).findPadraoIds()
    }

    @Test
    @DisplayName("Caller sem ATRIBUIR_ROLE ignora payload e recebe apenas roles padrão")
    fun `caller sem atribuir role ignora payload e recebe apenas roles padrao`() {
        val padraoId = UUID.randomUUID()
        val command = buildCommand(roleIds = setOf(UUID.randomUUID()), callerPodeAtribuirRole = false)
        whenever(roleRepository.findPadraoIds()).thenReturn(setOf(padraoId))
        whenever(validarAtribuicaoRoleService.validar(any(), any())).thenReturn(listOf(fakeRole))
        whenever(usuarioRepository.findByUsername(any())).thenReturn(null)
        whenever(membroRepository.existsByEmail(any())).thenReturn(false)
        whenever(membroRepository.existsByIdDeMolay(any())).thenReturn(false)
        whenever(membroRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH-DUMMY")
        whenever(usuarioRepository.save(any())).thenAnswer { it.getArgument(0) }
        whenever(gerarTokenAtivacaoUseCase.execute(any())).thenReturn("token-claro")
        whenever(montarEmailAtivacaoService.montar(any(), any(), any())).thenReturn(fakeEmail)

        service.execute(command)

        // Deve usar somente as roles padrão, ignorando o payload
        verify(roleRepository).findPadraoIds()
        verify(atribuirRoleService).atribuirRoles(any(), org.mockito.kotlin.eq(setOf(padraoId)))
        verify(validarAtribuicaoRoleService).validar(org.mockito.kotlin.eq(setOf(padraoId)), any())
    }
}
