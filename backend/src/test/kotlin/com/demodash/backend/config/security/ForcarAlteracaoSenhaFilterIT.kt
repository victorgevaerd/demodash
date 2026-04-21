package com.demodash.backend.config.security

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("ForcarAlteracaoSenhaFilter")
class ForcarAlteracaoSenhaFilterIT : BaseIntegrationTest() {
    @Autowired private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    companion object {
        private const val USER_EMAIL = "forcar@test.com"
        private const val USER_PASSWORD = "Senha123456"
        private const val NEW_PASSWORD = "NovaSenha123"
        private const val ME_URL = "/v1/me"
        private const val LOGOUT_URL = "/v1/auth/logout"
        private const val ALTERAR_SENHA_URL = "/v1/auth/alterar-senha"
    }

    private lateinit var authHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.email.set(USER_EMAIL)
            it.password.set(USER_PASSWORD)
        }
        // Força deveAlterarSenha=true diretamente no banco
        val entity = usuarioJpaRepository.findByEmailIgnoreCase(USER_EMAIL)!!
        usuarioJpaRepository.save(entity.copy(deveAlterarSenha = true))

        authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
    }

    @Nested
    @DisplayName("Com deveAlterarSenha=true")
    inner class ComDeveAlterarSenha {
        @Test
        @DisplayName("403: Deve bloquear acesso a rota arbitrária com SENHA_EXPIRADA")
        fun `deve bloquear acesso a rota arbitraria com SENHA_EXPIRADA`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("SENHA_EXPIRADA")
        }

        @Test
        @DisplayName("200: Deve permitir GET /v1/me (whitelisted)")
        fun `deve permitir GET me whitelisted`() {
            val response =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("204: Deve permitir PUT /v1/auth/alterar-senha (whitelisted)")
        fun `deve permitir PUT alterar-senha whitelisted`() {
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
        @DisplayName("204: Deve permitir POST /v1/auth/logout (whitelisted)")
        fun `deve permitir POST logout whitelisted`() {
            val response =
                restTemplate.exchange(
                    LOGOUT_URL,
                    HttpMethod.POST,
                    HttpEntity<Void>(authHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }
    }

    @Nested
    @DisplayName("Após alterar senha")
    inner class AposAlterarSenha {
        @Test
        @DisplayName("Deve liberar acesso após alterar senha com sucesso")
        fun `deve liberar acesso apos alterar senha com sucesso`() {
            // Altera a senha (whitelisted — passa mesmo com deveAlterarSenha=true)
            val alterarBody = mapOf("senha_atual" to USER_PASSWORD, "senha_nova" to NEW_PASSWORD)
            val alterarResponse =
                restTemplate.exchange(
                    ALTERAR_SENHA_URL,
                    HttpMethod.PUT,
                    HttpEntity(alterarBody, authHeaders),
                    Void::class.java,
                )
            assertThat(alterarResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            // Usa nova sessão emitida pelo alterar-senha
            val newSessionCookieHeader = alterarResponse.headers.getFirst(HttpHeaders.SET_COOKIE)!!
            val newSessionCookie = newSessionCookieHeader.split(";").first().trim()
            val newHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, newSessionCookie) }

            // Agora deve ter acesso a rotas antes bloqueadas
            val meResponse =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(newHeaders),
                    Void::class.java,
                )

            assertThat(meResponse.statusCode).isEqualTo(HttpStatus.OK)
        }
    }
}
