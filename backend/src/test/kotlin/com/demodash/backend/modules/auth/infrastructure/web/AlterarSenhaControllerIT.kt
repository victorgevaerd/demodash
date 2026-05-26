package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("PUT /v1/auth/alterar-senha")
class AlterarSenhaControllerIT : BaseIntegrationTest() {
    companion object {
        private const val ALTERAR_SENHA_URL = "/v1/auth/alterar-senha"
        private const val ME_URL = "/v1/me"
        private const val USER_EMAIL = "usuario@test.com"
        private const val USER_PASSWORD = "Senha12345678"
        private const val NEW_PASSWORD = "NovaSenha123"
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

    @Nested
    @DisplayName("204: Sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("204: Deve alterar a senha com credenciais corretas")
        fun `deve alterar a senha com credenciais corretas`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("Deve emitir novo cookie SESSION após alterar senha (rotação de sessão)")
        fun `deve emitir novo cookie SESSION apos alterar senha`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    Void::class.java,
                )

            val newSessionCookie = response.headers.getFirst(HttpHeaders.SET_COOKIE)
            assertThat(newSessionCookie).isNotNull()
            assertThat(newSessionCookie).contains("SESSION=")
        }

        @Test
        @DisplayName("Sessão antiga deve ser invalidada após alterar senha")
        fun `sessao antiga deve ser invalidada apos alterar senha`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            restTemplate.exchange(
                ALTERAR_SENHA_URL,
                HttpMethod.PUT,
                HttpEntity(body, authHeaders),
                Void::class.java,
            )

            // Tenta usar a sessão antiga — deve retornar 401
            val meResponse =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(meResponse.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("Todas as outras sessões do usuário devem ser invalidadas ao alterar senha")
        fun `todas as outras sessoes do usuario devem ser invalidadas ao alterar senha`() {
            val outroDispositivoHeaders = loginAs(USER_EMAIL, USER_PASSWORD)

            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            restTemplate.exchange(
                ALTERAR_SENHA_URL,
                HttpMethod.PUT,
                HttpEntity(body, authHeaders),
                Void::class.java,
            )

            val meResponse =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(outroDispositivoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(meResponse.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("Nova sessão emitida deve funcionar após alterar senha")
        fun `nova sessao emitida deve funcionar apos alterar senha`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val alterarResponse =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    Void::class.java,
                )

            val newSessionCookieHeader = alterarResponse.headers.getFirst(HttpHeaders.SET_COOKIE)!!
            val newSessionCookie = newSessionCookieHeader.split(";").first().trim()
            val newHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, newSessionCookie) }

            val meResponse =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(newHeaders),
                    MeResponse::class.java,
                )

            assertThat(meResponse.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(meResponse.body!!.email).isEqualTo(USER_EMAIL)
            assertThat(meResponse.body!!.deveAlterarSenha).isFalse()
        }
    }

    @Nested
    @DisplayName("4xx: Erros")
    inner class Erros {
        @Test
        @DisplayName("422: Deve retornar erro quando senha atual estiver incorreta")
        fun `deve retornar erro quando senha atual estiver incorreta`() {
            val body = mapOf("senha_atual" to "senhaErrada", "senha_nova" to NEW_PASSWORD)
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
            assertThat(response.body!!.errorCode).isEqualTo("BUSINESS_RULE_VIOLATION")
        }

        @Test
        @DisplayName("400: Deve retornar SENHA_FRACA quando nova senha tiver menos de 12 caracteres")
        fun `deve retornar SENHA_FRACA quando nova senha tiver menos de 12 caracteres`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to "Abc123")
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("SENHA_FRACA")
        }

        @Test
        @DisplayName("400: Deve retornar SENHA_FRACA quando nova senha não contiver letra e dígito")
        fun `deve retornar SENHA_FRACA quando nova senha nao contiver letra e digito`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to "123456789012")
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("SENHA_FRACA")
        }

        @Test
        @DisplayName("422: Deve retornar erro quando nova senha for igual à atual")
        fun `deve retornar erro quando nova senha for igual a atual`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
            assertThat(response.body!!.errorCode).isEqualTo("BUSINESS_RULE_VIOLATION")
        }

        @Test
        @DisplayName("401: Deve retornar erro sem sessão ativa")
        fun `deve retornar erro sem sessao ativa`() {
            val body = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val response =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(body, HttpHeaders()),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }
    }
}
