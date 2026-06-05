package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.common.exception.domain.OperacaoInvalidaException
import com.demodash.backend.modules.usuario.application.impl.AlterarStatusUsuarioService
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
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
class AlterarStatusUsuarioServiceTest {
    @Mock
    private lateinit var usuarioRepository: UsuarioRepository

    private lateinit var service: AlterarStatusUsuarioService

    companion object {
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
        private val CALLER_ID = UUID.fromString("11111111-0000-0000-0000-000000000001")
        private val TARGET_ID = UUID.fromString("22222222-0000-0000-0000-000000000002")
    }

    private val fixedClock = Clock.fixed(FAKE_INSTANT, FAKE_ZONE_ID)

    private fun makeUsuario(
        id: UUID = TARGET_ID,
        username: String = "alvo",
        email: String = "alvo@test.com",
        bloqueado: Boolean = false,
        pendenteAtivacao: Boolean = false,
        superuser: Boolean = false,
    ) = Usuario(
        id = id,
        username = username,
        email = email,
        passwordHash = "hash",
        bloqueado = bloqueado,
        pendenteAtivacao = pendenteAtivacao,
        superuser = superuser,
        createdAt = FAKE_INSTANT.minusSeconds(1000),
        updatedAt = FAKE_INSTANT.minusSeconds(1000),
    )

    @BeforeEach
    fun setUp() {
        service = AlterarStatusUsuarioService(usuarioRepository, fixedClock)
    }

    @Nested
    @DisplayName("desativar")
    inner class Desativar {
        @Test
        @DisplayName("200: Desativa usuário normal com sucesso — seta bloqueado=true")
        fun `desativa usuario normal com sucesso`() {
            val alvo = makeUsuario()
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.update(any())).thenAnswer { it.arguments[0] as Usuario }

            val result = service.desativar("alvo", CALLER_ID)

            assertThat(result.bloqueado).isTrue()
            assertThat(result.ativo).isFalse()
            assertThat(result.updatedAt).isEqualTo(FAKE_INSTANT)
            verify(usuarioRepository).update(any())
        }

        @Test
        @DisplayName("409 OPERACAO_INVALIDA: Desativar a própria conta é proibido")
        fun `desativar a propria conta retorna OPERACAO_INVALIDA`() {
            val alvo = makeUsuario(id = CALLER_ID)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)

            val ex = assertThrows<OperacaoInvalidaException> { service.desativar("alvo", CALLER_ID) }

            assertThat(ex.errorCode).isEqualTo("OPERACAO_INVALIDA")
            verify(usuarioRepository, never()).update(any())
        }

        @Test
        @DisplayName("409 ULTIMO_SUPERUSER: Desativar último superuser ativo é proibido")
        fun `desativar ultimo superuser ativo retorna ULTIMO_SUPERUSER`() {
            val alvo = makeUsuario(id = TARGET_ID, superuser = true)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.countSuperusersAtivos()).thenReturn(1L)

            val ex = assertThrows<OperacaoInvalidaException> { service.desativar("alvo", CALLER_ID) }

            assertThat(ex.errorCode).isEqualTo("ULTIMO_SUPERUSER")
            verify(usuarioRepository, never()).update(any())
        }

        @Test
        @DisplayName("200: Superuser pode ser desativado se existem outros superusers ativos")
        fun `superuser pode ser desativado se existem outros superusers ativos`() {
            val alvo = makeUsuario(id = TARGET_ID, superuser = true)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.countSuperusersAtivos()).thenReturn(2L)
            whenever(usuarioRepository.update(any())).thenAnswer { it.arguments[0] as Usuario }

            val result = service.desativar("alvo", CALLER_ID)

            assertThat(result.bloqueado).isTrue()
            assertThat(result.ativo).isFalse()
        }

        @Test
        @DisplayName("200: Superuser já bloqueado não dispara ULTIMO_SUPERUSER mesmo sendo o único")
        fun `superuser ja bloqueado nao dispara ULTIMO_SUPERUSER`() {
            val alvo = makeUsuario(id = TARGET_ID, superuser = true, bloqueado = true)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.update(any())).thenAnswer { it.arguments[0] as Usuario }

            val result = service.desativar("alvo", CALLER_ID)

            assertThat(result.ativo).isFalse()
            verify(usuarioRepository, never()).countSuperusersAtivos()
        }

        @Test
        @DisplayName("200: Desativar usuário pendente seta bloqueado=true mantendo pendenteAtivacao=true")
        fun `desativar usuario pendente preserva pendenteAtivacao`() {
            val alvo = makeUsuario(pendenteAtivacao = true)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.update(any())).thenAnswer { it.arguments[0] as Usuario }

            val result = service.desativar("alvo", CALLER_ID)

            assertThat(result.bloqueado).isTrue()
            assertThat(result.pendenteAtivacao).isTrue()
            assertThat(result.ativo).isFalse()
        }
    }

    @Nested
    @DisplayName("reativar")
    inner class Reativar {
        @Test
        @DisplayName("200: Reativa usuário bloqueado com sucesso — limpa bloqueado, preserva pendenteAtivacao")
        fun `reativa usuario bloqueado com sucesso`() {
            val alvo = makeUsuario(bloqueado = true, pendenteAtivacao = false)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.update(any())).thenAnswer { it.arguments[0] as Usuario }

            val result = service.reativar("alvo")

            assertThat(result.bloqueado).isFalse()
            assertThat(result.pendenteAtivacao).isFalse()
            assertThat(result.ativo).isTrue()
            assertThat(result.updatedAt).isEqualTo(FAKE_INSTANT)
            verify(usuarioRepository).update(any())
        }

        @Test
        @DisplayName("200: Reativar usuário já ativo é no-op (não chama update)")
        fun `reativar usuario ja ativo e no-op`() {
            val alvo = makeUsuario()
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)

            val result = service.reativar("alvo")

            assertThat(result.ativo).isTrue()
            verify(usuarioRepository, never()).update(any())
        }

        @Test
        @DisplayName("200: Reativar usuário pendente (não-bloqueado) é no-op — reativar não afeta pendenteAtivacao")
        fun `reativar usuario pendente nao-bloqueado e no-op`() {
            val alvo = makeUsuario(pendenteAtivacao = true, bloqueado = false)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)

            val result = service.reativar("alvo")

            assertThat(result.bloqueado).isFalse()
            assertThat(result.pendenteAtivacao).isTrue()
            assertThat(result.ativo).isFalse()
            verify(usuarioRepository, never()).update(any())
        }

        @Test
        @DisplayName("200: Reativar pendente+bloqueado levanta ban mantendo pendenteAtivacao=true")
        fun `reativar pendente bloqueado levanta ban mantendo pendente`() {
            val alvo = makeUsuario(bloqueado = true, pendenteAtivacao = true)
            whenever(usuarioRepository.findOneByUsername("alvo")).thenReturn(alvo)
            whenever(usuarioRepository.update(any())).thenAnswer { it.arguments[0] as Usuario }

            val result = service.reativar("alvo")

            assertThat(result.bloqueado).isFalse()
            assertThat(result.pendenteAtivacao).isTrue()
            assertThat(result.ativo).isFalse()
            verify(usuarioRepository).update(any())
        }
    }
}
