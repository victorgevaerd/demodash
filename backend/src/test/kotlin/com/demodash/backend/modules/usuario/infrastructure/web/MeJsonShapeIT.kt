package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.config.BaseIntegrationTest
import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("GET /v1/me — contrato JSON")
class MeJsonShapeIT : BaseIntegrationTest() {
    @Test
    @DisplayName("deve retornar campo authorities como array")
    fun `GET v1 me retorna authorities como array`() {
        usuarioFactory.create {
            it.email.set("admin@test.com")
            it.password.set("senha123")
            it.superuser.set(true)
        }
        val authHeaders = loginAs("admin@test.com", "senha123")
        val response =
            restTemplate.exchange(
                "/v1/me",
                HttpMethod.GET,
                HttpEntity<Void>(authHeaders),
                JsonNode::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body!!
        assertThat(body.has("authorities")).isTrue()
        assertThat(body.get("authorities").isArray).isTrue()
    }
}
