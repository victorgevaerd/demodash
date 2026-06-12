package com.demodash.backend.modules.usuario.infrastructure.security

import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class UsuarioAcessoExpressaoTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    private lateinit var expressao: UsuarioAcessoExpressao

    companion object {
        private val TARGET_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001")
        private val CALLER_ID = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002")
    }

    @BeforeEach
    fun setUp() {
        expressao = UsuarioAcessoExpressao(usuarioRepository)
    }

    private fun makePrincipal(userId: UUID) =
        UsuarioPrincipal(
            usuarioId = userId,
            usuarioUsername = "test",
            usuarioEmail = "test@test.com",
            membroId = null,
            passwordHash = "hash",
            superuser = false,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            grantedAuthorities = emptyList(),
        )

    private fun makeUsuario(id: UUID) =
        Usuario(
            id = id,
            username = "alvo",
            email = "alvo@test.com",
            passwordHash = "hash",
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )

    @Nested
    @DisplayName("isSelf")
    inner class IsSelf {
        @Test
        @DisplayName("true quando principal é o dono do recurso")
        fun `true quando o id do usuario bate com o do principal`() {
            val usuario = makeUsuario(CALLER_ID)
            whenever(usuarioRepository.findByUsername("alvo")).thenReturn(usuario)

            assertThat(expressao.isSelf("alvo", makePrincipal(CALLER_ID))).isTrue()
        }

        @Test
        @DisplayName("false quando ids diferem")
        fun `false quando ids diferem`() {
            val usuario = makeUsuario(TARGET_ID)
            whenever(usuarioRepository.findByUsername("alvo")).thenReturn(usuario)

            assertThat(expressao.isSelf("alvo", makePrincipal(CALLER_ID))).isFalse()
        }

        @Test
        @DisplayName("false quando principal não é UsuarioPrincipal")
        fun `false quando principal nao e UsuarioPrincipal`() {
            assertThat(expressao.isSelf("alvo", "principal-invalido")).isFalse()
            assertThat(expressao.isSelf("alvo", null)).isFalse()
        }

        @Test
        @DisplayName("false quando usuário não existe")
        fun `false quando usuario nao existe`() {
            whenever(usuarioRepository.findByUsername("inexistente")).thenReturn(null)

            assertThat(expressao.isSelf("inexistente", makePrincipal(CALLER_ID))).isFalse()
        }
    }
}
