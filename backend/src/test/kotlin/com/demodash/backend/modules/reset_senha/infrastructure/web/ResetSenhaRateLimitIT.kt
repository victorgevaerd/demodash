package com.demodash.backend.modules.reset_senha.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.reset_senha.infrastructure.web.dto.ConsumirResetSenhaRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

@DisplayName("Rate limit — POST /v1/auth/resetar-senha")
class ResetSenhaRateLimitIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/auth/resetar-senha"
    }

    @Test
    @DisplayName("429: Deve bloquear na 4ª tentativa e retornar Retry-After")
    fun `deve bloquear na 4a tentativa e retornar Retry-After`() {
        // application-integration-test.yml: reset-senha-capacity=3
        val request = ConsumirResetSenhaRequest(token = "qualquer-token", senhaNova = "senhaValida123")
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
