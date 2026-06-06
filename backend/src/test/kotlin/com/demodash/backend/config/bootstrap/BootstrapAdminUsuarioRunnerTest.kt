package com.demodash.backend.config.bootstrap

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioAdminUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validation
import org.assertj.core.api.Assertions.assertThat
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
import org.slf4j.LoggerFactory
import org.springframework.boot.DefaultApplicationArguments
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("BootstrapAdminUsuarioRunner")
class BootstrapAdminUsuarioRunnerTest {
    @Mock
    private lateinit var criarUsuarioAdminUseCase: CriarUsuarioAdminUseCase

    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    private val validator = Validation.buildDefaultValidatorFactory().validator

    private val fakeAdmin =
        Usuario(
            id = UUID.randomUUID(),
            username = "admin",
            email = "admin@test.com",
            passwordHash = "HASH",
            superuser = true,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = true,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )

    private fun runner(
        email: String = "admin@test.com",
        password: String = "Senha12345678",
        username: String = "admin",
    ) = BootstrapAdminUsuarioRunner(
        criarUsuarioAdminUseCase,
        usuarioRepository,
        BootstrapProperties(adminUsername = username, adminEmail = email, adminPassword = password),
        validator,
    )

    @Test
    @DisplayName("Deve ignorar bootstrap quando superuser já existe")
    fun `deve ignorar bootstrap quando superuser ja existe`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(true)

        runner().run(DefaultApplicationArguments())

        verify(criarUsuarioAdminUseCase, never()).execute(any())
    }

    @Test
    @DisplayName("Deve lançar ConstraintViolationException se adminEmail estiver em branco")
    fun `deve lancar ConstraintViolationException se adminEmail estiver em branco`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)

        assertThrows<ConstraintViolationException> { runner(email = "   ").run(DefaultApplicationArguments()) }

        verify(criarUsuarioAdminUseCase, never()).execute(any())
    }

    @Test
    @DisplayName("Deve lançar ConstraintViolationException se adminEmail for inválido")
    fun `deve lancar ConstraintViolationException se adminEmail for invalido`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)

        assertThrows<ConstraintViolationException> {
            runner(
                email = "nao-e-um-email",
            ).run(DefaultApplicationArguments())
        }

        verify(criarUsuarioAdminUseCase, never()).execute(any())
    }

    @Test
    @DisplayName("Deve lançar ConstraintViolationException se adminPassword estiver em branco")
    fun `deve lancar ConstraintViolationException se adminPassword estiver em branco`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)

        assertThrows<ConstraintViolationException> { runner(password = "").run(DefaultApplicationArguments()) }

        verify(criarUsuarioAdminUseCase, never()).execute(any())
    }

    @Test
    @DisplayName("Deve lançar ConstraintViolationException se adminPassword tiver menos de 12 caracteres")
    fun `deve lancar ConstraintViolationException se adminPassword tiver menos de 12 chars`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)

        assertThrows<ConstraintViolationException> { runner(password = "Senha123").run(DefaultApplicationArguments()) }

        verify(criarUsuarioAdminUseCase, never()).execute(any())
    }

    @Test
    @DisplayName("Deve lançar ConstraintViolationException se adminPassword não tiver letra e dígito")
    fun `deve lancar ConstraintViolationException se adminPassword nao tiver letra e digito`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)

        assertThrows<ConstraintViolationException> {
            runner(password = "somenteleeeeeetras").run(DefaultApplicationArguments())
        }

        verify(criarUsuarioAdminUseCase, never()).execute(any())
    }

    @Test
    @DisplayName("Deve fazer trim do email e password antes de validar e usar")
    fun `deve fazer trim do email e password antes de validar e usar`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)
        whenever(criarUsuarioAdminUseCase.execute(any())).thenReturn(fakeAdmin)

        runner(email = "  admin@test.com  ", password = "  Senha12345678  ").run(DefaultApplicationArguments())

        verify(criarUsuarioAdminUseCase).execute(
            CriarUsuarioAdminUseCase.CriarAdminCommand(
                username = "admin",
                email = "admin@test.com",
                password = "Senha12345678",
            ),
        )
    }

    @Test
    @DisplayName("Deve usar 'admin' como username padrão quando adminUsername estiver em branco")
    fun `deve usar admin como username padrao quando adminUsername estiver em branco`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)
        whenever(criarUsuarioAdminUseCase.execute(any())).thenReturn(fakeAdmin)

        runner(username = "   ").run(DefaultApplicationArguments())

        verify(criarUsuarioAdminUseCase).execute(
            CriarUsuarioAdminUseCase.CriarAdminCommand(
                username = "admin",
                email = "admin@test.com",
                password = "Senha12345678",
            ),
        )
    }

    @Test
    @DisplayName("Deve criar admin com username, email e senha informados")
    fun `deve criar admin com username email e senha informados`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)
        whenever(criarUsuarioAdminUseCase.execute(any())).thenReturn(fakeAdmin)

        runner(
            email = "admin@test.com",
            password = "Senha12345678",
            username = "superadmin",
        ).run(DefaultApplicationArguments())

        verify(criarUsuarioAdminUseCase).execute(
            CriarUsuarioAdminUseCase.CriarAdminCommand(
                username = "superadmin",
                email = "admin@test.com",
                password = "Senha12345678",
            ),
        )
    }

    @Test
    @DisplayName("Deve logar username e email mas nunca a senha no bootstrap")
    fun `deve logar username e email mas nunca a senha no bootstrap`() {
        whenever(usuarioRepository.existsBySuperuserTrue()).thenReturn(false)
        whenever(criarUsuarioAdminUseCase.execute(any())).thenReturn(fakeAdmin)

        val logger = LoggerFactory.getLogger(BootstrapAdminUsuarioRunner::class.java) as Logger
        val appender = ListAppender<ILoggingEvent>().also { it.start() }
        logger.addAppender(appender)

        try {
            runner(email = "admin@test.com", password = "SenhaSecreta123", username = "admin")
                .run(DefaultApplicationArguments())
        } finally {
            logger.detachAppender(appender)
        }

        val mensagens = appender.list.map { it.formattedMessage }
        assertThat(mensagens).anyMatch { it.contains("admin") && it.contains("admin@test.com") }
        assertThat(mensagens).noneMatch { it.contains("SenhaSecreta123") }
    }
}
