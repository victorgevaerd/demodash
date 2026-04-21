package com.demodash.backend.modules.auth.application.port

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.BusinessRuleException
import com.demodash.backend.modules.auth.application.impl.AlterarSenhaService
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
import org.mockito.kotlin.argThat
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("AlterarSenhaService")
class AlterarSenhaServiceTest {
    @Mock private lateinit var usuarioRepository: UsuarioRepository

    @Mock private lateinit var passwordEncoderPort: PasswordEncoderPort

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: AlterarSenhaUseCase

    private val usuarioExistente =
        Usuario(
            id = UUID.randomUUID(),
            username = "usuario",
            email = "usuario@test.com",
            passwordHash = "HASH-ATUAL",
            ativo = true,
            deveAlterarSenha = true,
            createdAt = Instant.parse("2024-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2024-01-01T00:00:00Z"),
        )

    @BeforeEach
    fun setup() {
        service = AlterarSenhaService(usuarioRepository, passwordEncoderPort, fixedClock)
    }

    @Test
    @DisplayName("Deve alterar a senha com sucesso e limpar deveAlterarSenha")
    fun `deve alterar a senha com sucesso e limpar deveAlterarSenha`() {
        val command =
            AlterarSenhaUseCase.AlterarSenhaCommand(
                email = "usuario@test.com",
                senhaAtual = "senhaAtual",
                senhaNova = "senhaNova123",
            )
        whenever(usuarioRepository.findOneByEmail("usuario@test.com")).thenReturn(usuarioExistente)
        whenever(passwordEncoderPort.matches("senhaAtual", "HASH-ATUAL")).thenReturn(true)
        whenever(passwordEncoderPort.matches("senhaNova123", "HASH-ATUAL")).thenReturn(false)
        whenever(passwordEncoderPort.encode("senhaNova123")).thenReturn("HASH-NOVA")
        whenever(usuarioRepository.update(any())).thenAnswer { it.getArgument(0) as Usuario }

        service.execute(command)

        verify(usuarioRepository).update(
            argThat { passwordHash == "HASH-NOVA" && !deveAlterarSenha },
        )
    }

    @Test
    @DisplayName("Deve lançar BusinessRuleException quando senha atual estiver incorreta")
    fun `deve lancar BusinessRuleException quando senha atual estiver incorreta`() {
        val command =
            AlterarSenhaUseCase.AlterarSenhaCommand(
                email = "usuario@test.com",
                senhaAtual = "senhaErrada",
                senhaNova = "senhaNova123",
            )
        whenever(usuarioRepository.findOneByEmail("usuario@test.com")).thenReturn(usuarioExistente)
        whenever(passwordEncoderPort.matches("senhaErrada", "HASH-ATUAL")).thenReturn(false)

        val ex = assertThrows<BusinessRuleException> { service.execute(command) }

        assertThat(ex.errorCode).isEqualTo("BUSINESS_RULE_VIOLATION")
        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Deve lançar BusinessRuleException quando nova senha for igual à atual por igualdade de string")
    fun `deve lancar BusinessRuleException quando nova senha for igual a atual por string`() {
        val command =
            AlterarSenhaUseCase.AlterarSenhaCommand(
                email = "usuario@test.com",
                senhaAtual = "senhaIgual123",
                senhaNova = "senhaIgual123",
            )
        whenever(usuarioRepository.findOneByEmail("usuario@test.com")).thenReturn(usuarioExistente)
        whenever(passwordEncoderPort.matches("senhaIgual123", "HASH-ATUAL")).thenReturn(true)

        assertThrows<BusinessRuleException> { service.execute(command) }

        verify(usuarioRepository, never()).update(any())
    }

    @Test
    @DisplayName("Deve lançar BusinessRuleException quando nova senha produzir o mesmo hash (defesa em profundidade)")
    fun `deve lancar BusinessRuleException quando nova senha produzir o mesmo hash`() {
        val command =
            AlterarSenhaUseCase.AlterarSenhaCommand(
                email = "usuario@test.com",
                senhaAtual = "senhaAtual",
                senhaNova = "senhaNova123",
            )
        whenever(usuarioRepository.findOneByEmail("usuario@test.com")).thenReturn(usuarioExistente)
        // Senha atual correta
        whenever(passwordEncoderPort.matches("senhaAtual", "HASH-ATUAL")).thenReturn(true)
        // Strings diferentes, mas produzem o mesmo hash (defesa em profundidade)
        whenever(passwordEncoderPort.matches("senhaNova123", "HASH-ATUAL")).thenReturn(true)

        assertThrows<BusinessRuleException> { service.execute(command) }

        verify(usuarioRepository, never()).update(any())
    }
}
