package com.demodash.backend.modules.usuario.infrastructure.persistence.mapper

import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.persistence.entity.UsuarioEntity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mapstruct.factory.Mappers
import java.time.Instant
import java.util.UUID

class UsuarioPersistenceMapperTest {
    private val mapper = Mappers.getMapper(UsuarioPersistenceMapper::class.java)

    companion object {
        private val FAKE_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
        private val FAKE_INSTANT = Instant.parse("2025-01-01T10:00:00Z")
    }

    @Test
    fun `deve mapear de Entity para Domain`() {
        val entity =
            UsuarioEntity(
                id = FAKE_UUID,
                username = "teste",
                email = "teste@email.com",
                passwordHash = "senha123",
                superuser = false,
                ativo = true,
                deveAlterarSenha = false,
                membroId = null,
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        val domain = mapper.toDomain(entity)

        assertThat(domain).isNotNull().isInstanceOf(Usuario::class.java)
        assertThat(domain.id).isEqualTo(FAKE_UUID)
        assertThat(domain.username).isEqualTo("teste")
        assertThat(domain.email).isEqualTo("teste@email.com")
        assertThat(domain.passwordHash).isEqualTo("senha123")
        assertThat(domain.superuser).isFalse()
        assertThat(domain.ativo).isTrue()
        assertThat(domain.deveAlterarSenha).isFalse()
        assertThat(domain.membroId).isNull()
        assertThat(domain.roleIds).isEmpty()
        assertThat(domain.createdAt).isEqualTo(FAKE_INSTANT)
        assertThat(domain.updatedAt).isEqualTo(FAKE_INSTANT)
    }

    @Test
    fun `deve mapear de Domain para Entity`() {
        val domain =
            Usuario(
                id = FAKE_UUID,
                username = "teste",
                email = "teste@email.com",
                passwordHash = "senha123",
                superuser = true,
                ativo = true,
                deveAlterarSenha = true,
                createdAt = FAKE_INSTANT,
                updatedAt = FAKE_INSTANT,
            )

        val entity = mapper.toEntity(domain)

        assertThat(entity).isNotNull().isInstanceOf(UsuarioEntity::class.java)
        assertThat(entity.id).isEqualTo(FAKE_UUID)
        assertThat(entity.username).isEqualTo("teste")
        assertThat(entity.email).isEqualTo("teste@email.com")
        assertThat(entity.passwordHash).isEqualTo("senha123")
        assertThat(entity.superuser).isTrue()
        assertThat(entity.ativo).isTrue()
        assertThat(entity.deveAlterarSenha).isTrue()
        assertThat(entity.createdAt).isEqualTo(FAKE_INSTANT)
        assertThat(entity.updatedAt).isEqualTo(FAKE_INSTANT)
    }
}
