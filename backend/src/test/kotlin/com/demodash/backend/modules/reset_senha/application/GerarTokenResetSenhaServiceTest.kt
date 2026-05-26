package com.demodash.backend.modules.reset_senha.application

import com.demodash.backend.modules.reset_senha.application.impl.GerarTokenResetSenhaService
import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.domain.port.TokenResetSenhaRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("GerarTokenResetSenhaService")
class GerarTokenResetSenhaServiceTest {
    @Mock private lateinit var tokenResetSenhaRepository: TokenResetSenhaRepository

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T12:00:00Z"), ZoneId.of("UTC"))
    private val usuarioId = UUID.randomUUID()
    private lateinit var service: GerarTokenResetSenhaService

    @BeforeEach
    fun setUp() {
        service = GerarTokenResetSenhaService(tokenResetSenhaRepository, fixedClock, tokenTtlHoras = 48)
        whenever(tokenResetSenhaRepository.save(any())).thenAnswer { it.getArgument(0) as TokenResetSenha }
    }

    @Test
    @DisplayName("Token retornado tem 43 caracteres (32 bytes em base64url sem padding)")
    fun `token retornado tem tamanho correto para 32 bytes`() {
        val tokenClaro = service.executar(usuarioId)

        assertThat(tokenClaro).hasSize(43)
        assertThat(tokenClaro).matches("[A-Za-z0-9_-]+")
    }

    @Test
    @DisplayName("Hash do token salvo é SHA-256 hex determinístico do token em claro")
    fun `hash salvo e sha256 do token em claro`() {
        val tokenClaro = service.executar(usuarioId)
        val esperadoHash = TokenResetSenha.sha256hex(tokenClaro)

        val captor = argumentCaptor<TokenResetSenha>()
        verify(tokenResetSenhaRepository).save(captor.capture())
        assertThat(captor.firstValue.tokenHash).isEqualTo(esperadoHash)
    }

    @Test
    @DisplayName("Cada chamada gera tokens em claro distintos")
    fun `cada chamada gera token distinto`() {
        val token1 = service.executar(usuarioId)
        val token2 = service.executar(usuarioId)

        assertThat(token1).isNotEqualTo(token2)
    }

    @Test
    @DisplayName("Invalida tokens ativos do usuário antes de salvar o novo")
    fun `invalida tokens ativos antes de gerar novo`() {
        service.executar(usuarioId)

        val order = Mockito.inOrder(tokenResetSenhaRepository)
        order.verify(tokenResetSenhaRepository).invalidarTokensAtivos(usuarioId)
        order.verify(tokenResetSenhaRepository).save(any())
    }

    @Test
    @DisplayName("Token salvo expira em TTL horas a partir do instante fixo")
    fun `token expira no instante correto`() {
        service.executar(usuarioId)

        val captor = argumentCaptor<TokenResetSenha>()
        verify(tokenResetSenhaRepository).save(captor.capture())
        val token = captor.firstValue
        assertThat(token.expiraEm).isEqualTo(Instant.parse("2025-06-03T12:00:00Z"))
    }
}
