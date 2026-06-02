package com.demodash.backend.modules.usuario.application.port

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
    @DisplayName("Deve atualizar updatedAt e preservar username, email e passwordHash")
    fun `deve atualizar updatedAt e preservar campos imutaveis`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(nome = null)

        whenever(usuarioRepository.findOneByUsername("userOriginal")).thenReturn(usuarioOriginal)
        whenever(usuarioRepository.update(any<Usuario>())).thenAnswer { it.getArgument(0) }

        val result = atualizarUsuarioUseCase.execute("userOriginal", command)

        assertThat(result.usuario.username).isEqualTo("userOriginal")
        assertThat(result.usuario.email).isEqualTo("original@email.com")
        assertThat(result.usuario.passwordHash).isEqualTo("hash_senha123")
        assertThat(result.usuario.updatedAt > result.usuario.createdAt).isTrue
        verify(usuarioRepository).update(any<Usuario>())
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException se o usuário a ser atualizado não existir")
    fun `deve lancar ResourceNotFoundException se o usuario nao existir`() {
        val command = AtualizarUsuarioUseCase.AtualizarUsuarioCommand(nome = null)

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
}
