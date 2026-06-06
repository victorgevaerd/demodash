package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

@DisplayName("Login com ativo=false")
class LoginComAtivoFalseIT : BaseIntegrationTest() {
    companion object {
        private const val LOGIN_URL = "/v1/auth/login"
        private const val USER_EMAIL = "inativo@test.com"
        private const val USER_PASSWORD = "Senha123456"
    }

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.email.set(USER_EMAIL)
            it.password.set(USER_PASSWORD)
            it.bloqueado.set(true)
        }
    }

    @Test
    @DisplayName("403: Deve retornar ACCOUNT_RESTRICTED ao tentar login com ativo=false")
    fun `deve retornar ACCOUNT_RESTRICTED ao tentar login com ativo false`() {
        val request = mapOf("email" to USER_EMAIL, "password" to USER_PASSWORD)
        val response = restTemplate.postForEntity(LOGIN_URL, request, ApiErrorResponse::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCOUNT_RESTRICTED")
    }
}
