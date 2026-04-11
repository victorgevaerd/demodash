package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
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

class AuthControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    companion object {
        private const val LOGIN_URL = "/v1/auth/login"
        private const val LOGOUT_URL = "/v1/auth/logout"
        private const val ME_URL = "/v1/me"
        private const val USER_EMAIL = "usuario@test.com"
        private const val USER_PASSWORD = "senha123"
    }

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.email.set(USER_EMAIL)
            it.password.set(USER_PASSWORD)
        }
    }

    @Nested
    @DisplayName("POST $LOGIN_URL")
    inner class Login {
        @Test
        @DisplayName("200: Deve autenticar com credenciais válidas e retornar cookie SESSION")
        fun `deve autenticar com credenciais validas e retornar cookie SESSION`() {
            val request = mapOf("email" to USER_EMAIL, "password" to USER_PASSWORD)
            val response = restTemplate.postForEntity(LOGIN_URL, request, Void::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

            val setCookieHeader = response.headers.getFirst(HttpHeaders.SET_COOKIE) ?: ""
            assertThat(setCookieHeader).contains("SESSION=")
            assertThat(setCookieHeader).doesNotContain("SESSION=;")
        }

        @Test
        @DisplayName("401: Deve retornar erro ao autenticar com senha incorreta")
        fun `deve retornar erro ao autenticar com senha incorreta`() {
            val request = mapOf("email" to USER_EMAIL, "password" to "senhaErrada")
            val response = restTemplate.postForEntity(LOGIN_URL, request, ApiErrorResponse::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
            assertThat(response.body).isNotNull.satisfies({ body ->
                assertThat(body!!.errorCode).isEqualTo("INVALID_CREDENTIALS")
            })
        }

        @Test
        @DisplayName("401: Deve retornar erro ao autenticar com email inexistente")
        fun `deve retornar erro ao autenticar com email inexistente`() {
            val request = mapOf("email" to "inexistente@test.com", "password" to USER_PASSWORD)
            val response = restTemplate.postForEntity(LOGIN_URL, request, ApiErrorResponse::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
            assertThat(response.body).isNotNull.satisfies({ body ->
                assertThat(body!!.errorCode).isEqualTo("INVALID_CREDENTIALS")
            })
        }

        @Test
        @DisplayName("400: Deve retornar erro de validação para email malformado")
        fun `deve retornar erro de validacao para email malformado`() {
            val request = mapOf("email" to "email-invalido", "password" to USER_PASSWORD)
            val response = restTemplate.postForEntity(LOGIN_URL, request, ApiErrorResponse::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body).isNotNull.satisfies({ body ->
                assertThat(body!!.errorCode).isEqualTo("VALIDATION_ERROR")
                assertThat(body.details).isNotEmpty
                assertThat(body.details!!.any { it.field == "email" }).isTrue
            })
        }

        @Test
        @DisplayName("400: Deve retornar erro de validação para campos em branco")
        fun `deve retornar erro de validacao para campos em branco`() {
            val request = mapOf("email" to "", "password" to "")
            val response = restTemplate.postForEntity(LOGIN_URL, request, ApiErrorResponse::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body).isNotNull.satisfies({ body ->
                assertThat(body!!.errorCode).isEqualTo("VALIDATION_ERROR")
                assertThat(body.details).isNotEmpty
            })
        }

        @Test
        @DisplayName("200: Deve emitir novo SESSION id no login (proteção contra session fixation)")
        fun `deve emitir novo session id no login para evitar session fixation`() {
            // Simula um atacante enviando um cookie SESSION forjado no login. Uma implementação
            // vulnerável manteria o mesmo id após a autenticação; a implementação correta gera
            // um novo id (invalidando a sessão anônima anterior).
            val forgedSessionValue = "id-forjado-por-atacante"
            val headers =
                HttpHeaders().apply {
                    add(HttpHeaders.COOKIE, "SESSION=$forgedSessionValue")
                    contentType = org.springframework.http.MediaType.APPLICATION_JSON
                }
            val body = mapOf("email" to USER_EMAIL, "password" to USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    LOGIN_URL,
                    HttpMethod.POST,
                    HttpEntity(body, headers),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

            val setCookieHeader = response.headers.getFirst(HttpHeaders.SET_COOKIE) ?: ""
            assertThat(setCookieHeader).contains("SESSION=")
            // O cookie emitido deve ser diferente do id forjado enviado pelo cliente.
            assertThat(setCookieHeader).doesNotContain("SESSION=$forgedSessionValue")
            val newSessionValue = setCookieHeader.substringAfter("SESSION=").substringBefore(";")
            assertThat(newSessionValue).isNotEqualTo(forgedSessionValue)
            assertThat(newSessionValue).isNotBlank()
        }

        @Test
        @DisplayName("429: Deve retornar Too Many Requests ao exceder o limite de tentativas de login")
        fun `deve retornar 429 ao exceder o limite de tentativas de login`() {
            // application-integration-test.yml define login-capacity=3, portanto a 4ª
            // tentativa (capacity + 1) deve ser bloqueada com 429.
            val request = mapOf("email" to USER_EMAIL, "password" to "senhaErrada")
            repeat(3) {
                restTemplate.postForEntity(LOGIN_URL, request, Void::class.java)
            }

            val blockedResponse =
                restTemplate.postForEntity(LOGIN_URL, request, ApiErrorResponse::class.java)

            assertThat(blockedResponse.statusCode).isEqualTo(HttpStatus.TOO_MANY_REQUESTS)
            assertThat(blockedResponse.body!!.errorCode).isEqualTo("TOO_MANY_REQUESTS")
            assertThat(blockedResponse.headers.getFirst("Retry-After")).isNotNull()
        }
    }

    @Nested
    @DisplayName("POST $LOGOUT_URL")
    inner class Logout {
        @Test
        @DisplayName("204: Deve efetuar logout de uma sessão ativa e limpar o cookie SESSION")
        fun `deve efetuar logout de uma sessao ativa e limpar o cookie SESSION`() {
            val authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(LOGOUT_URL, HttpMethod.POST, HttpEntity<Void>(authHeaders), Void::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            val setCookieHeader = response.headers.getFirst(HttpHeaders.SET_COOKIE) ?: ""
            assertThat(setCookieHeader).contains("SESSION=")
            assertThat(setCookieHeader).containsAnyOf("Max-Age=0", "Expires=")
        }

        @Test
        @DisplayName("204: Deve retornar 204 mesmo sem sessão ativa (idempotente)")
        fun `deve retornar 204 mesmo sem sessao ativa (idempotente)`() {
            val response =
                restTemplate.exchange(LOGOUT_URL, HttpMethod.POST, HttpEntity.EMPTY, Void::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }
    }

    @Nested
    @DisplayName("GET $ME_URL")
    inner class Me {
        @Test
        @DisplayName("200: Deve retornar os dados do usuário autenticado")
        fun `deve retornar os dados do usuario autenticado`() {
            val authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    UsuarioResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).isNotNull.satisfies({ body ->
                assertThat(body!!.email).isEqualTo(USER_EMAIL)
                assertThat(body.id).isNotNull()
            })
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão ativa")
        fun `deve retornar Unauthorized sem sessao ativa`() {
            val response =
                restTemplate.exchange(ME_URL, HttpMethod.GET, HttpEntity.EMPTY, ApiErrorResponse::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
            assertThat(response.body!!.errorCode).isEqualTo("UNAUTHORIZED")
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized e invalidar sessão se o usuário for deletado")
        fun `deve retornar 401 e invalidar sessao se o usuario for deletado com sessao ativa`() {
            // Simula o cenário em que um usuário é removido por um admin enquanto ainda tem
            // uma sessão ativa. A chamada subsequente a /me deve retornar 401 (não 404) e
            // invalidar a sessão no banco para liberar o espaço em TB_SESSIONS.
            val authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)

            // Remove o usuário diretamente no banco, mantendo a sessão HTTP intacta.
            val entity = usuarioJpaRepository.findByEmailIgnoreCase(USER_EMAIL)!!
            usuarioJpaRepository.delete(entity)

            val response =
                restTemplate.exchange(
                    ME_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }
    }
}
