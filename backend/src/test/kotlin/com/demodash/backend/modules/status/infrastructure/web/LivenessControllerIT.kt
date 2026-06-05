package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.config.BaseIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

@DisplayName("GET /healthz — liveness endpoint")
class LivenessControllerIT : BaseIntegrationTest() {
    @Nested
    @DisplayName("Usuário anônimo")
    inner class UsuarioAnonimo {
        @Test
        @DisplayName("200: retorna status ok sem autenticação")
        fun `retorna 200 sem autenticacao`() {
            val response = restTemplate.getForEntity("/healthz", Map::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!["status"]).isEqualTo("ok")
        }

        @Test
        @DisplayName("405: método POST não suportado")
        fun `post nao suportado`() {
            val response = restTemplate.postForEntity("/healthz", null, Map::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED)
        }
    }
}
