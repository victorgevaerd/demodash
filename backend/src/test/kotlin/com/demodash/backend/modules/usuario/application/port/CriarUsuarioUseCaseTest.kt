package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.modules.usuario.application.impl.CriarUsuarioService
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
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
class CriarUsuarioUseCaseTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    @Mock
    private lateinit var passwordEncoderPort: PasswordEncoderPort

    private lateinit var criarUsuarioUseCase: CriarUsuarioUseCase

    companion object {
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
        private val FAKE_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
    }

    private val fixedClock = Clock.fixed(FAKE_INSTANT, FAKE_ZONE_ID)

    @BeforeEach
    fun setupMocks() {
        criarUsuarioUseCase = CriarUsuarioService(usuarioRepository, passwordEncoderPort, fixedClock)
    }

    @Test
    @DisplayName("Deve criar um novo usuário com sucesso")
    fun `deve criar um novo usuario com sucesso`() {
        val command =
            CriarUsuarioUseCase.CriarUsuarioCommand(
                username = "novoUsuario",
                email = "novo@email.com",
                password = "senha123",
            )

        whenever(usuarioRepository.findByUsername("novoUsuario")).thenReturn(null)
        whenever(usuarioRepository.findByEmail("novo@email.com")).thenReturn(null)
        whenever(passwordEncoderPort.encode("senha123")).thenReturn("HASH-SENHA123")

        whenever(usuarioRepository.save(any<Usuario>())).thenAnswer {
            it.getArgument(0)
        }

        val usuarioCriado = criarUsuarioUseCase.execute(command)

        assertThat(usuarioCriado).isNotNull()
        assertThat(usuarioCriado.username).isEqualTo("novoUsuario")
        assertThat(usuarioCriado.email).isEqualTo("novo@email.com")
        assertThat(usuarioCriado.passwordHash).isEqualTo("HASH-SENHA123")
        assertThat(usuarioCriado.createdAt).isEqualTo(FAKE_INSTANT)
        assertThat(usuarioCriado.updatedAt).isEqualTo(FAKE_INSTANT)

        verify(usuarioRepository).save(any<Usuario>())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se o username já existir")
    fun `deve lancar ConflictException se o username ja existir`() {
        val command =
            CriarUsuarioUseCase.CriarUsuarioCommand(
                username = "usuarioExistente",
                email = "novo@email.com",
                password = "senha123",
            )

        val usuarioExistente =
            Usuario(
                id = FAKE_UUID,
                username = "usuarioExistente",
                email = "existente@email.com",
                passwordHash = "outrasenha",
                createdAt = FAKE_INSTANT.minusSeconds(1000),
                updatedAt = FAKE_INSTANT.minusSeconds(1000),
            )

        whenever(usuarioRepository.findByUsername("usuarioExistente")).thenReturn(usuarioExistente)

        val exception =
            assertThrows<ConflictException> {
                criarUsuarioUseCase.execute(command)
            }

        assertThat(exception.message).isEqualTo("Username 'usuarioExistente' já está em uso.")
        assertThat(
            exception.userAction,
        ).isEqualTo("O nome de usuário informado já está cadastrado. Por favor, escolha outro.")

        verify(usuarioRepository, never()).findByEmail(any())
        verify(usuarioRepository, never()).save(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se o email já existir")
    fun `deve lancar ConflictException se o email ja existir`() {
        val command =
            CriarUsuarioUseCase.CriarUsuarioCommand(
                username = "novoUsuario",
                email = "email.existente@email.com",
                password = "senha123",
            )

        val usuarioExistente =
            Usuario(
                id = FAKE_UUID,
                username = "outroUsuario",
                email = "email.existente@email.com",
                passwordHash = "outrasenha",
                createdAt = FAKE_INSTANT.minusSeconds(1000),
                updatedAt = FAKE_INSTANT.minusSeconds(1000),
            )

        whenever(usuarioRepository.findByUsername("novoUsuario")).thenReturn(null)
        whenever(usuarioRepository.findByEmail("email.existente@email.com")).thenReturn(usuarioExistente)

        val exception =
            assertThrows<ConflictException> {
                criarUsuarioUseCase.execute(command)
            }

        assertThat(exception.message).isEqualTo("Email 'email.existente@email.com' já está em uso.")
        assertThat(exception.userAction).isEqualTo("O e-mail informado já está cadastrado. Por favor, utilize outro.")

        verify(usuarioRepository, never()).save(any())
    }
}
