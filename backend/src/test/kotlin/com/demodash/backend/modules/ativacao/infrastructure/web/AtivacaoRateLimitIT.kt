package com.demodash.backend.modules.ativacao.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.ativacao.infrastructure.web.dto.AtivarContaRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

@DisplayName("Rate limit — POST /v1/auth/ativar-conta")
class AtivacaoRateLimitIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/auth/ativar-conta"
    }

    @Test
    @DisplayName("429: Deve bloquear na 4ª tentativa e retornar Retry-After")
    fun `deve bloquear na 4a tentativa e retornar Retry-After`() {
        // application-integration-test.yml: ativacao-capacity=3
        val request = AtivarContaRequest(token = "qualquer-token", senha = "senhaValida123")
        repeat(3) {
            restTemplate.postForEntity(BASE_URL, request, Void::class.java)
        }

        val blockedResponse =
            restTemplate.postForEntity(BASE_URL, request, ApiErrorResponse::class.java)

        assertThat(blockedResponse.statusCode).isEqualTo(HttpStatus.TOO_MANY_REQUESTS)
        assertThat(blockedResponse.body!!.errorCode).isEqualTo("TOO_MANY_REQUESTS")
        assertThat(blockedResponse.headers.getFirst("Retry-After")).isNotNull()
    }
}
