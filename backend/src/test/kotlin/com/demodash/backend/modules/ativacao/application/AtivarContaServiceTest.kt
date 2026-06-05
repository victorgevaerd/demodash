package com.demodash.backend.modules.ativacao.application

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.SenhaFracaException
import com.demodash.backend.modules.ativacao.application.impl.AtivarContaService
import com.demodash.backend.modules.ativacao.application.port.AtivarContaUseCase
import com.demodash.backend.modules.ativacao.domain.exception.TokenInvalidoException
import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import com.demodash.backend.modules.ativacao.domain.port.TokenAtivacaoRepository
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
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("AtivarContaService")
class AtivarContaServiceTest {
    @Mock private lateinit var tokenAtivacaoRepository: TokenAtivacaoRepository

    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var passwordEncoderPort: PasswordEncoderPort

    private val now = Instant.parse("2025-06-01T12:00:00Z")
    private val fixedClock = Clock.fixed(now, ZoneId.of("UTC"))
    private val usuarioId = UUID.randomUUID()
    private val tokenClaro = "tokenDeAtivacaoValido123"
    private val tokenHash = TokenAtivacao.sha256hex(tokenClaro)

    private lateinit var service: AtivarContaService

    private val tokenValido =
        TokenAtivacao(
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

    private val usuarioInativo =
        Usuario(
            id = usuarioId,
            username = "novomembro",
            email = "novomembro@test.com",
            passwordHash = "HASH_DUMMY",
            pendenteAtivacao = true,
            deveAlterarSenha = false,
            createdAt = now.minusSeconds(3600),
            updatedAt = now.minusSeconds(3600),
        )

    @BeforeEach
    fun setUp() {
        service = AtivarContaService(tokenAtivacaoRepository, usuarioRepository, passwordEncoderPort, fixedClock)
    }

    @Test
    @DisplayName("Sucesso: marca pendenteAtivacao=false, deveAlterarSenha=false e registra usadoEm")
    fun `sucesso marca usuario ativo e token usado`() {
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioInativo)
        whenever(passwordEncoderPort.encode("senhaValida123")).thenReturn("HASH_NOVA")
        whenever(usuarioRepository.update(any())).thenAnswer { it.getArgument(0) as Usuario }
        whenever(tokenAtivacaoRepository.update(any())).thenAnswer { it.getArgument(0) as TokenAtivacao }

        service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))

        verify(usuarioRepository).update(
            argThat {
                !pendenteAtivacao &&
                    ativo &&
                    !deveAlterarSenha &&
                    passwordHash == "HASH_NOVA"
            },
        )
        verify(tokenAtivacaoRepository).update(argThat { usadoEm != null })
    }

    @Test
    @DisplayName("Token não encontrado lança TokenInvalidoException")
    fun `token nao encontrado lanca excecao`() {
        whenever(tokenAtivacaoRepository.findByTokenHash(any())).thenReturn(null)

        assertThrows<TokenInvalidoException> {
            service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))
        }

        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Token já usado lança TokenInvalidoException")
    fun `token ja usado lanca excecao`() {
        val tokenUsado = tokenValido.copy(usadoEm = now.minusSeconds(60))
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenUsado)

        assertThrows<TokenInvalidoException> {
            service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))
        }
    }

    @Test
    @DisplayName("Token expirado lança TokenInvalidoException")
    fun `token expirado lanca excecao`() {
        val tokenExpirado = tokenValido.copy(expiraEm = now.minusSeconds(1))
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenExpirado)

        assertThrows<TokenInvalidoException> {
            service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))
        }
    }

    @Test
    @DisplayName("Token invalidado por re-emissão lança TokenInvalidoException")
    fun `token invalidado lanca excecao`() {
        val tokenInvalidado = tokenValido.copy(invalidadoEm = now.minusSeconds(60))
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenInvalidado)

        assertThrows<TokenInvalidoException> {
            service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))
        }
    }

    @ParameterizedTest
    @ValueSource(strings = ["curta1", "semdigito_aqui", "12345678901"])
    @DisplayName("Senha fraca lança SenhaFracaException antes de consultar o token")
    fun `senha fraca lanca SenhaFracaException`(senhaFraca: String) {
        assertThrows<SenhaFracaException> {
            service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = senhaFraca))
        }

        verify(tokenAtivacaoRepository, never()).findByTokenHash(any())
    }

    @Test
    @DisplayName("Usuário não-pendente (já ativou) lança TokenInvalidoException (anti-enumeração)")
    fun `usuario ja ativo lanca TokenInvalidoException`() {
        val usuarioJaAtivado = usuarioInativo.copy(pendenteAtivacao = false)
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioJaAtivado)

        assertThrows<TokenInvalidoException> {
            service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))
        }

        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Usuário bloqueado+pendente: ativação zera pendenteAtivacao mas preserva bloqueado")
    fun `usuario bloqueado pendente completa ativacao mas permanece bloqueado`() {
        val usuarioBloqueadoPendente = usuarioInativo.copy(bloqueado = true, pendenteAtivacao = true)
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioBloqueadoPendente)
        whenever(passwordEncoderPort.encode("senhaValida123")).thenReturn("HASH_NOVA")
        whenever(usuarioRepository.update(any())).thenAnswer { it.getArgument(0) as Usuario }
        whenever(tokenAtivacaoRepository.update(any())).thenAnswer { it.getArgument(0) as TokenAtivacao }

        service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))

        // pendenteAtivacao zerado, bloqueado permanece — ativo ainda é false
        verify(usuarioRepository).update(argThat { !pendenteAtivacao && bloqueado && !ativo })
    }

    @Test
    @DisplayName("Sucesso invalida outros tokens do usuário após marcar como usado")
    fun `sucesso invalida outros tokens apos uso`() {
        whenever(tokenAtivacaoRepository.findByTokenHash(tokenHash)).thenReturn(tokenValido)
        whenever(usuarioRepository.findOneById(usuarioId)).thenReturn(usuarioInativo)
        whenever(passwordEncoderPort.encode(any())).thenReturn("HASH_NOVA")
        whenever(usuarioRepository.update(any())).thenAnswer { it.getArgument(0) as Usuario }
        whenever(tokenAtivacaoRepository.update(any())).thenAnswer { it.getArgument(0) as TokenAtivacao }

        service.execute(AtivarContaUseCase.AtivarContaCommand(token = tokenClaro, senha = "senhaValida123"))

        verify(tokenAtivacaoRepository).invalidarTokensAtivos(usuarioId)
    }
}
