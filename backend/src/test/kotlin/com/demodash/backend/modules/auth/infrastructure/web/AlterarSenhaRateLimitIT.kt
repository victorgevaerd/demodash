package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("Rate limit — PUT /v1/auth/alterar-senha")
class AlterarSenhaRateLimitIT : BaseIntegrationTest() {
    companion object {
        private const val ALTERAR_SENHA_URL = "/v1/auth/alterar-senha"
        private const val USER_EMAIL = "ratelimit@test.com"
        private const val USER_PASSWORD = "Senha123456"
    }

    private lateinit var authHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.email.set(USER_EMAIL)
            it.password.set(USER_PASSWORD)
        }
        authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
    }

    @Test
    @DisplayName("429: Deve bloquear na 4ª tentativa e retornar Retry-After")
    fun `deve bloquear na 4a tentativa e retornar Retry-After`() {
        // application-integration-test.yml: login-capacity=4; @BeforeEach consome 1 token (login).
        // As 3 tentativas abaixo consomem os 3 tokens restantes (retornam 422 por senha errada)
        val wrongBody = mapOf("senha_atual" to "senhaErrada", "senha_nova" to "NovaSenha123")
        repeat(3) {
            restTemplate.exchange(
                ALTERAR_SENHA_URL,
                HttpMethod.PUT,
                HttpEntity(wrongBody, authHeaders),
                Void::class.java,
            )
        }

        val blockedResponse =
            restTemplate.exchange(
                ALTERAR_SENHA_URL,
                HttpMethod.PUT,
                HttpEntity(wrongBody, authHeaders),
                ApiErrorResponse::class.java,
            )

        assertThat(blockedResponse.statusCode).isEqualTo(HttpStatus.TOO_MANY_REQUESTS)
        assertThat(blockedResponse.body!!.errorCode).isEqualTo("TOO_MANY_REQUESTS")
        assertThat(blockedResponse.headers.getFirst("Retry-After")).isNotNull()
    }
}
