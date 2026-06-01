package com.demodash.backend.common.security.serialization

import com.demodash.backend.common.security.AuthorizablePrincipal
import com.demodash.backend.common.security.permissao.Permissao
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.module.SimpleModule
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID

private data class SensitiveDto(
    val id: UUID,
    val publico: String,
    @get:SensitiveField(authority = [Permissao.USUARIO_LISTAR])
    val porAuthority: String?,
    @get:SensitiveField(allowOwner = true)
    val porOwner: String?,
    @get:SensitiveField(superuserOnly = true)
    val somenteAdmin: String?,
) : OwnedResource {
    @get:JsonIgnore
    override val ownerId: UUID get() = id
}

@DisplayName("SensitiveFieldSerializerModifier — integração Jackson standalone")
class SensitiveFieldSerializerModifierTest {
    private val mapper: ObjectMapper =
        ObjectMapper().registerModule(
            SimpleModule().setSerializerModifier(SensitiveFieldSerializerModifier()),
        )

    private val fixedId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val otherId = UUID.fromString("00000000-0000-0000-0000-000000000002")

    private val dto =
        SensitiveDto(
            id = fixedId,
            publico = "valor-publico",
            porAuthority = "valor-authority",
            porOwner = "valor-owner",
            somenteAdmin = "valor-admin",
        )

    private fun loginAs(
        isSuperuser: Boolean = false,
        authorityNames: Set<String> = emptySet(),
        principalId: UUID = otherId,
    ) {
        val p =
            object : AuthorizablePrincipal {
                override val principalId = principalId
                override val isSuperuser = isSuperuser
                override val authorityNames = authorityNames
            }
        SecurityContextHolder.getContext().authentication = UsernamePasswordAuthenticationToken(p, null, emptyList())
    }

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
    }

    @Nested
    @DisplayName("Anônimo (sem autenticação)")
    inner class Anonimo {
        @Test
        fun `omite todos os campos sensíveis e preserva campo público`() {
            SecurityContextHolder.clearContext()
            val json = mapper.writeValueAsString(dto)
            assertThat(json).contains("valor-publico")
            assertThat(json).doesNotContain("valor-authority", "valor-owner", "valor-admin")
        }
    }

    @Nested
    @DisplayName("Superuser")
    inner class Superuser {
        @Test
        fun `inclui todos os campos sensíveis`() {
            loginAs(isSuperuser = true)
            val json = mapper.writeValueAsString(dto)
            assertThat(json).contains("valor-authority", "valor-owner", "valor-admin")
        }
    }

    @Nested
    @DisplayName("allowOwner — dono do recurso")
    inner class AllowOwner {
        @Test
        fun `inclui campo quando principalId bate com ownerId`() {
            loginAs(principalId = fixedId)
            val json = mapper.writeValueAsString(dto)
            assertThat(json).contains("valor-owner")
        }

        @Test
        fun `omite campo quando principalId não bate com ownerId`() {
            loginAs(principalId = otherId)
            val json = mapper.writeValueAsString(dto)
            assertThat(json).doesNotContain("valor-owner")
        }
    }

    @Nested
    @DisplayName("authority")
    inner class Authority {
        @Test
        fun `inclui campo quando authority confere`() {
            loginAs(authorityNames = setOf(Permissao.USUARIO_LISTAR.codigo))
            val json = mapper.writeValueAsString(dto)
            assertThat(json).contains("valor-authority")
        }

        @Test
        fun `omite campo quando authority não confere`() {
            loginAs(authorityNames = setOf(Permissao.ROLE_DELETAR.codigo))
            val json = mapper.writeValueAsString(dto)
            assertThat(json).doesNotContain("valor-authority")
        }
    }
}
