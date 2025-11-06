package com.demodash.backend.modules.usuario.infrastructure.web.mapper

import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mapstruct.factory.Mappers
import java.time.Instant
import java.util.UUID

class UsuarioWebMapperTest {
    private val mapper = Mappers.getMapper(UsuarioWebMapper::class.java)

    companion object {
        private val FAKE_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
    }

    @Test
    fun `deve mapear de Criar Request DTO para Criar Command`() {
        val request =
            CriarUsuarioRequest(
                username = "teste",
                email = "teste@email.com",
                password = "senha123",
            )

        val command = mapper.toCommand(request)

        assertThat(command)
            .isNotNull()
            .isInstanceOf(CriarUsuarioUseCase.CriarUsuarioCommand::class.java)
        assertThat(command.username).isEqualTo("teste")
        assertThat(command.email).isEqualTo("teste@email.com")
        assertThat(command.password).isEqualTo("senha123")
    }

    @Test
    fun `deve mapear de Atualizar Request DTO para Atualizar Command`() {
        val request =
            AtualizarUsuarioRequest(
                username = "novoUser",
                email = "novo@email.com",
                password = "novaSenha",
            )

        val command = mapper.toCommand(request)

        assertThat(command)
            .isNotNull()
            .isInstanceOf(AtualizarUsuarioUseCase.AtualizarUsuarioCommand::class.java)
        assertThat(command.username).isEqualTo("novoUser")
        assertThat(command.email).isEqualTo("novo@email.com")
        assertThat(command.password).isEqualTo("novaSenha")
    }

    @Test
    fun `deve mapear de Atualizar Request DTO para Atualizar Command (campos nulos)`() {
        val request =
            AtualizarUsuarioRequest(
                username = null,
                email = "parcial@email.com",
                password = null,
            )

        val command = mapper.toCommand(request)

        assertThat(command)
            .isNotNull()
            .isInstanceOf(AtualizarUsuarioUseCase.AtualizarUsuarioCommand::class.java)
        assertThat(command.username).isNull()
        assertThat(command.email).isEqualTo("parcial@email.com")
        assertThat(command.password).isNull()
    }

    @Test
    fun `deve mapear de Domain para Response DTO`() {
        val domain =
            Usuario(
                id = FAKE_UUID,
                username = "teste",
                email = "teste@email.com",
                passwordHash = "senha123",
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        val response = mapper.toResponse(domain)

        assertThat(response)
            .isNotNull()
            .isInstanceOf(UsuarioResponse::class.java)
        assertThat(response.id).isEqualTo(FAKE_UUID)
        assertThat(response.username).isEqualTo("teste")
        assertThat(response.email).isEqualTo("teste@email.com")
        assertThat(response.passwordHash).isEqualTo("senha123")
        assertThat(response.createdAt).isEqualTo(FAKE_INSTANT)
        assertThat(response.updatedAt).isEqualTo(FAKE_INSTANT)
    }
}
