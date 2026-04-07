package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.application.impl.ConsultarUsuarioAutenticadoService
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class ConsultarUsuarioAutenticadoUseCaseTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    private lateinit var consultarUsuarioAutenticadoUseCase: ConsultarUsuarioAutenticadoUseCase

    companion object {
        private val FAKE_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
    }

    @BeforeEach
    fun setup() {
        consultarUsuarioAutenticadoUseCase = ConsultarUsuarioAutenticadoService(usuarioRepository)
    }

    @Test
    @DisplayName("Deve retornar o usuário autenticado com sucesso se encontrado pelo email")
    fun `deve retornar o usuario autenticado com sucesso se encontrado pelo email`() {
        val email = "usuario@email.com"
        val usuarioMock =
            Usuario(
                id = FAKE_UUID,
                username = "usuarioExistente",
                email = email,
                passwordHash = "hashDaSenha",
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        whenever(usuarioRepository.findByEmail(email)).thenReturn(usuarioMock)

        val resultado = consultarUsuarioAutenticadoUseCase.execute(email)

        assertThat(resultado).isNotNull()
        assertThat(resultado!!.id).isEqualTo(FAKE_UUID)
        assertThat(resultado.email).isEqualTo(email)
        assertThat(resultado.username).isEqualTo("usuarioExistente")

        verify(usuarioRepository).findByEmail(email)
    }

    @Test
    @DisplayName("Deve retornar null se o usuário da sessão não existir mais no banco")
    fun `deve retornar null se o usuario da sessao nao existir mais no banco`() {
        val email = "removido@email.com"

        whenever(usuarioRepository.findByEmail(email)).thenReturn(null)

        val resultado = consultarUsuarioAutenticadoUseCase.execute(email)

        assertThat(resultado).isNull()
        verify(usuarioRepository).findByEmail(email)
    }
}
