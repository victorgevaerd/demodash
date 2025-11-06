package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.usuario.application.impl.ConsultarUsuarioService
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class ConsultarUsuarioUseCaseTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    private lateinit var consultarUsuarioUseCase: ConsultarUsuarioUseCase

    companion object {
        private val FAKE_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
    }

    @BeforeEach
    fun setupMocks() {
        consultarUsuarioUseCase = ConsultarUsuarioService(usuarioRepository)
    }

    @Test
    @DisplayName("Deve retornar o usuário com sucesso se encontrado")
    fun `deve retornar o usuario com sucesso se encontrado`() {
        val username = "usuarioExistente"
        val usuarioMock =
            Usuario(
                id = FAKE_UUID,
                username = username,
                email = "existente@email.com",
                passwordHash = "senha123",
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        whenever(usuarioRepository.findOneByUsername(username)).thenReturn(usuarioMock)

        val usuarioEncontrado = consultarUsuarioUseCase.execute(username)

        assertThat(usuarioEncontrado).isNotNull()
        assertThat(usuarioEncontrado.id).isEqualTo(FAKE_UUID)
        assertThat(usuarioEncontrado.username).isEqualTo(username)

        verify(usuarioRepository).findOneByUsername(username)
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException se o usuário não for encontrado")
    fun `deve lancar ResourceNotFoundException se o usuario nao for encontrado`() {
        val username = "usuarioInexistente"

        whenever(
            usuarioRepository.findOneByUsername(username),
        ).thenThrow(ResourceNotFoundException("Usuário", username))

        val exception =
            assertThrows<ResourceNotFoundException> {
                consultarUsuarioUseCase.execute(username)
            }

        assertThat(
            exception.message,
        ).isEqualTo("Recurso 'Usuário' com identificador 'usuarioInexistente' não foi encontrado.")
        assertThat(
            exception.userAction,
        ).isEqualTo("O item que você está tentando acessar não existe ou foi movido.")

        verify(usuarioRepository).findOneByUsername(username)
    }
}
