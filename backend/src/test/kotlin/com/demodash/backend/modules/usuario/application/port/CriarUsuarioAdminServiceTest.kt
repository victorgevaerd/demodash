package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.modules.usuario.application.impl.CriarUsuarioAdminService
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@ExtendWith(MockitoExtension::class)
@DisplayName("CriarUsuarioAdminService")
class CriarUsuarioAdminServiceTest {
    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var passwordEncoderPort: PasswordEncoderPort

    private val fixedClock = Clock.fixed(Instant.parse("2025-01-01T10:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: CriarUsuarioAdminUseCase

    @BeforeEach
    fun setup() {
        service = CriarUsuarioAdminService(usuarioRepository, passwordEncoderPort, fixedClock)
    }

    @Test
    @DisplayName("Deve criar admin com superuser=true, ativo=true e deveAlterarSenha=true")
    fun `deve criar admin com superuser ativo e deveAlterarSenha corretos`() {
        val command =
            CriarUsuarioAdminUseCase.CriarAdminCommand(
                username = "superadmin",
                email = "admin@test.com",
                password = "Senha123",
            )
        whenever(passwordEncoderPort.encode("Senha123")).thenReturn("HASH")
        whenever(usuarioRepository.save(any<Usuario>())).thenAnswer { it.getArgument(0) as Usuario }

        val result = service.execute(command)

        assertThat(result.superuser).isTrue()
        assertThat(result.ativo).isTrue()
        assertThat(result.deveAlterarSenha).isTrue()
        assertThat(result.email).isEqualTo("admin@test.com")
        assertThat(result.username).isEqualTo("superadmin")
    }

    @Test
    @DisplayName("Deve codificar a senha antes de salvar")
    fun `deve codificar a senha antes de salvar`() {
        val command =
            CriarUsuarioAdminUseCase.CriarAdminCommand(
                username = "superadmin",
                email = "admin@test.com",
                password = "SenhaBruta",
            )
        whenever(passwordEncoderPort.encode("SenhaBruta")).thenReturn("HASH-CODIFICADO")
        whenever(usuarioRepository.save(any<Usuario>())).thenAnswer { it.getArgument(0) as Usuario }

        val result = service.execute(command)

        assertThat(result.passwordHash).isEqualTo("HASH-CODIFICADO")
        verify(passwordEncoderPort).encode("SenhaBruta")
    }
}
