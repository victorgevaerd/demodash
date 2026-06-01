package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.application.impl.AtualizarUsuarioService
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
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
class AtualizarUsuarioUseCaseTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    @Mock
    private lateinit var membroRepository: MembroRepository

    private lateinit var atualizarUsuarioUseCase: AtualizarUsuarioUseCase

    companion object {
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
        private val FAKE_UUID_USER_A = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        private val FAKE_UUID_USER_B = UUID.fromString("987e6543-e21b-12d3-a456-426614174999")
    }

    private val fixedClock = Clock.fixed(FAKE_INSTANT, FAKE_ZONE_ID)

    private val usuarioOriginal =
        Usuario(
            id = FAKE_UUID_USER_A,
            username = "userOriginal",
            email = "original@email.com",
            passwordHash = "hash_senha123",
            createdAt = FAKE_INSTANT.minusSeconds(1000),
            updatedAt = FAKE_INSTANT.minusSeconds(1000),
        )

    @BeforeEach
    fun setupMocks() {
        atualizarUsuarioUseCase = AtualizarUsuarioService(usuarioRepository, membroRepository, fixedClock)
    }

    @Test
    @DisplayName("Deve atualizar username e email com sucesso")
    fun `deve atualizar username e email com sucesso`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(username = "userNovo", email = "novo@email.com")

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.findByUsername("userNovo")).thenReturn(null)
        whenever(usuarioRepository.findByEmail("novo@email.com")).thenReturn(null)
        whenever(usuarioRepository.update(any<Usuario>())).thenAnswer { it.getArgument(0) }

        val result = atualizarUsuarioUseCase.execute("userOriginal", command)

        assertThat(result.usuario.id).isEqualTo(FAKE_UUID_USER_A)
        assertThat(result.usuario.username).isEqualTo("userNovo")
        assertThat(result.usuario.email).isEqualTo("novo@email.com")
        assertThat(result.usuario.passwordHash).isEqualTo("hash_senha123")
        assertThat(result.usuario.updatedAt > result.usuario.createdAt).isTrue
        verify(usuarioRepository).update(any<Usuario>())
    }

    @Test
    @DisplayName("Deve atualizar apenas campos não nulos (atualização parcial) e preservar o hash da senha")
    fun `deve atualizar apenas campos nao nulos e preservar hash da senha`() {
        val command =
            AtualizarUsuarioUseCase.AtualizarUsuarioCommand(username = null, email = "email.parcial@email.com")

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.findByEmail("email.parcial@email.com")).thenReturn(null)
        whenever(usuarioRepository.update(any<Usuario>())).thenAnswer { it.getArgument(0) }

        val result = atualizarUsuarioUseCase.execute("userOriginal", command)

        assertThat(result.usuario.username).isEqualTo("userOriginal")
        assertThat(result.usuario.email).isEqualTo("email.parcial@email.com")
        assertThat(result.usuario.passwordHash).isEqualTo("hash_senha123")
        assertThat(result.usuario.updatedAt > result.usuario.createdAt).isTrue
        verify(usuarioRepository, never()).findByUsername("userOriginal")
        verify(usuarioRepository).update(any<Usuario>())
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException se o usuário a ser atualizado não existir")
    fun `deve lancar ResourceNotFoundException se o usuario nao existir`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(email = "q@q.com", username = null)

        whenever(usuarioRepository.findOneByUsername("usuarioInexistente")).thenThrow(
            ResourceNotFoundException(resourceName = "Usuário", resourceId = "usuarioInexistente"),
        )

        val exception =
            assertThrows<ResourceNotFoundException> {
                atualizarUsuarioUseCase.execute("usuarioInexistente", command)
            }

        assertThat(exception.message)
            .isEqualTo("Recurso 'Usuário' com identificador 'usuarioInexistente' não foi encontrado.")
        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se o novo username já estiver em uso por outro usuário")
    fun `deve lancar ConflictException se o novo username ja estiver em uso por outro`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(username = "usernameConflitante", email = null)

        val outroUsuario =
            Usuario(
                id = FAKE_UUID_USER_B,
                username = "usernameConflitante",
                email = "outro@email.com",
                passwordHash = "senha999",
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.findByUsername("usernameConflitante")).thenReturn(outroUsuario)

        val exception =
            assertThrows<ConflictException> {
                atualizarUsuarioUseCase.execute("userOriginal", command)
            }

        assertThat(exception.message).isEqualTo("Username 'usernameConflitante' já está em uso.")
        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException se o novo email já estiver em uso por outro usuário")
    fun `deve lancar ConflictException se o novo email ja estiver em uso por outro`() {
        val command =
            AtualizarUsuarioUseCase.AtualizarUsuarioCommand(
                username = null,
                email = "emailConflitante@email.com",
            )

        val outroUsuario =
            Usuario(
                id = FAKE_UUID_USER_B,
                username = "outroUser",
                email = "emailConflitante@email.com",
                passwordHash = "senha999",
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.findByEmail("emailConflitante@email.com")).thenReturn(outroUsuario)

        val exception =
            assertThrows<ConflictException> {
                atualizarUsuarioUseCase.execute("userOriginal", command)
            }

        assertThat(exception.message).isEqualTo("Email 'emailConflitante@email.com' já está em uso.")
        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("NÃO deve lançar conflito se o username for o mesmo (apenas case diferente)")
    fun `nao deve lancar conflito se o username for o mesmo (apenas case diferente)`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(username = "USERORIGINAL", email = null)

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.update(any<Usuario>())).thenAnswer { it.getArgument(0) }

        val result = atualizarUsuarioUseCase.execute("userOriginal", command)

        assertThat(result.usuario.username).isEqualTo("USERORIGINAL")
        assertThat(result.usuario.updatedAt > result.usuario.createdAt).isTrue
        verify(usuarioRepository, never()).findByUsername("USERORIGINAL")
        verify(usuarioRepository).update(any<Usuario>())
    }

    @Test
    @DisplayName("NÃO deve lançar conflito se o email for o mesmo (apenas case diferente)")
    fun `nao deve lancar conflito se o email for o mesmo (apenas case diferente)`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(username = null, email = "ORIGINAL@EMAIL.COM")

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.update(any<Usuario>())).thenAnswer { it.getArgument(0) }

        val result = atualizarUsuarioUseCase.execute("userOriginal", command)

        assertThat(result.usuario.email).isEqualTo("ORIGINAL@EMAIL.COM")
        assertThat(result.usuario.updatedAt > result.usuario.createdAt).isTrue
        verify(usuarioRepository, never()).findByEmail("ORIGINAL@EMAIL.COM")
        verify(usuarioRepository).update(any<Usuario>())
    }
}
