package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.time.LocalDate

@DisplayName("GET /v1/usuarios/{username} — statusMembro calculado")
class StatusMembroNoEndpointIT : BaseIntegrationTest() {
    private lateinit var authHeaders: HttpHeaders

    @BeforeEach
    fun setupAuth() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set("auth@test.com")
            it.password.set("Auth@Test123")
        }
        authHeaders = loginAs("auth@test.com", "Auth@Test123")
    }

    @Test
    @DisplayName("Deve retornar ATIVO para membro com 20 anos")
    fun `deve retornar ATIVO para membro com 20 anos`() {
        val membro =
            membroFactory.create {
                it.dataNascimento.set(LocalDate.now().minusYears(20))
            }
        val usuario = usuarioFactory.create { it.membroId.set(membro.id) }

        val response =
            restTemplate.exchange(
                "/v1/usuarios/${usuario.username}",
                HttpMethod.GET,
                HttpEntity<Void>(authHeaders),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.statusMembro).isEqualTo("ATIVO")
    }

    @Test
    @DisplayName("Deve retornar SENIOR para membro com 21 anos")
    fun `deve retornar SENIOR para membro com 21 anos`() {
        val membro =
            membroFactory.create {
                it.dataNascimento.set(LocalDate.now().minusYears(21))
            }
        val usuario = usuarioFactory.create { it.membroId.set(membro.id) }

        val response =
            restTemplate.exchange(
                "/v1/usuarios/${usuario.username}",
                HttpMethod.GET,
                HttpEntity<Void>(authHeaders),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.statusMembro).isEqualTo("SENIOR")
    }

    @Test
    @DisplayName("Deve retornar null para superuser sem membro")
    fun `deve retornar null para superuser sem membro`() {
        val admin = usuarioFactory.create { it.superuser.set(true) }

        val response =
            restTemplate.exchange(
                "/v1/usuarios/${admin.username}",
                HttpMethod.GET,
                HttpEntity<Void>(authHeaders),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.statusMembro).isNull()
    }
}
