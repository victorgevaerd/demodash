package com.demodash.backend.modules.reset_senha.application

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.SenhaFracaException
import com.demodash.backend.modules.reset_senha.application.impl.ConsumirResetSenhaService
import com.demodash.backend.modules.reset_senha.application.port.ConsumirResetSenhaUseCase
import com.demodash.backend.modules.reset_senha.domain.exception.TokenResetSenhaInvalidoException
import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.domain.port.TokenResetSenhaRepository
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("ConsumirResetSenhaService")
class ConsumirResetSenhaServiceTest {
    @Mock private lateinit var tokenResetSenhaRepository: TokenResetSenhaRepository

    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var passwordEncoderPort: PasswordEncoderPort

    @Mock private lateinit var sessionRepository: FindByIndexNameSessionRepository<out Session>

    private val now = Instant.parse("2025-06-01T12:00:00Z")
    private val fixedClock = Clock.fixed(now, ZoneId.of("UTC"))
    private val usuarioId = UUID.randomUUID()
    private val tokenClaro = "tokenDeResetSenhaValido123"
    private val tokenHash = TokenResetSenha.sha256hex(tokenClaro)

    private lateinit var service: ConsumirResetSenhaService

    private val tokenValido =
        TokenResetSenha(
            id = UUID.randomUUID(),
            usuarioId = usuarioId,
            tokenHash = tokenHash,
            criadoEm = now.minusSeconds(3600),
            expiraEm = now.plusSeconds(3600),
            usadoEm = null,
            invalidadoEm = null,
            createdAt = now.minusSeconds(3600),
            updatedAt = now.minusSeconds(3600),
        )

    private val usuarioAtivo =
        Usuario(
            id = usuarioId,
            username = "membro",
            email = "membro@test.com",
            passwordHash = "HASH_ANTIGA",
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            createdAt = now.minusSeconds(3600),
            updatedAt = now.minusSeconds(3600),
        )

    @BeforeEach
    fun setUp() {
        service =
            ConsumirResetSenhaService(
                tokenResetSenhaRepository,
                usuarioRepository,
                passwordEncoderPort,
                sessionRepository,
                fixedClock,
            )
    }

    @Test
    @DisplayName("Sucesso: atualiza passwordHash, deveAlterarSenha=false e marca token como usado")
    fun `sucesso atualiza senha e marca token usado`() {
        whenever(tokenResetSenhaRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioAtivo)
        whenever(passwordEncoderPort.encode("senhaValida123")).thenReturn("HASH_NOVA")
        whenever(usuarioRepository.update(any())).thenAnswer { it.getArgument(0) as Usuario }
        whenever(tokenResetSenhaRepository.update(any())).thenAnswer { it.getArgument(0) as TokenResetSenha }
        whenever(sessionRepository.findByIndexNameAndIndexValue(any(), any())).thenReturn(emptyMap())

        service.execute(
            ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
        )

        verify(usuarioRepository).update(argThat { !deveAlterarSenha && passwordHash == "HASH_NOVA" })
        verify(tokenResetSenhaRepository).update(argThat { usadoEm != null })
    }

    @Test
    @DisplayName("Token não encontrado lança TokenResetSenhaInvalidoException")
    fun `token nao encontrado lanca excecao`() {
        whenever(tokenResetSenhaRepository.findByTokenHash(any())).thenReturn(null)

        assertThrows<TokenResetSenhaInvalidoException> {
            service.execute(
                ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
            )
        }

        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Token já usado lança TokenResetSenhaInvalidoException")
    fun `token ja usado lanca excecao`() {
        val tokenUsado = tokenValido.copy(usadoEm = now.minusSeconds(60))
        whenever(tokenResetSenhaRepository.findByTokenHash(tokenHash)).thenReturn(tokenUsado)

        assertThrows<TokenResetSenhaInvalidoException> {
            service.execute(
                ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
            )
        }
    }

    @Test
    @DisplayName("Token expirado lança TokenResetSenhaInvalidoException")
    fun `token expirado lanca excecao`() {
        val tokenExpirado = tokenValido.copy(expiraEm = now.minusSeconds(1))
        whenever(tokenResetSenhaRepository.findByTokenHash(tokenHash)).thenReturn(tokenExpirado)

        assertThrows<TokenResetSenhaInvalidoException> {
            service.execute(
                ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
            )
        }
    }

    @Test
    @DisplayName("Token invalidado por re-emissão lança TokenResetSenhaInvalidoException")
    fun `token invalidado lanca excecao`() {
        val tokenInvalidado = tokenValido.copy(invalidadoEm = now.minusSeconds(60))
        whenever(tokenResetSenhaRepository.findByTokenHash(tokenHash)).thenReturn(tokenInvalidado)

        assertThrows<TokenResetSenhaInvalidoException> {
            service.execute(
                ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
            )
        }
    }

    @ParameterizedTest
    @ValueSource(strings = ["curta1", "semdigito_aqui", "12345678901"])
    @DisplayName("Senha fraca lança SenhaFracaException antes de consultar o token")
    fun `senha fraca lanca SenhaFracaException`(senhaFraca: String) {
        assertThrows<SenhaFracaException> {
            service.execute(
                ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = senhaFraca),
            )
        }

        verify(tokenResetSenhaRepository, never()).findByTokenHash(any())
    }

    @Test
    @DisplayName("Usuário inativo lança TokenResetSenhaInvalidoException (anti-enumeração)")
    fun `usuario inativo lanca TokenResetSenhaInvalidoException`() {
        val usuarioInativo = usuarioAtivo.copy(bloqueado = true)
        whenever(tokenResetSenhaRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioInativo)

        assertThrows<TokenResetSenhaInvalidoException> {
            service.execute(
                ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
            )
        }

        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Sucesso invalida outros tokens do usuário após marcar como usado")
    fun `sucesso invalida outros tokens apos uso`() {
        whenever(tokenResetSenhaRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioAtivo)
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH_NOVA")
        whenever(usuarioRepository.update(any())).thenAnswer { it.getArgument(0) as Usuario }
        whenever(tokenResetSenhaRepository.update(any())).thenAnswer { it.getArgument(0) as TokenResetSenha }
        whenever(sessionRepository.findByIndexNameAndIndexValue(any(), any())).thenReturn(emptyMap())

        service.execute(
            ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(token = tokenClaro, senhaNova = "senhaValida123"),
        )

        verify(tokenResetSenhaRepository).invalidarTokensAtivos(usuarioId)
    }
}
