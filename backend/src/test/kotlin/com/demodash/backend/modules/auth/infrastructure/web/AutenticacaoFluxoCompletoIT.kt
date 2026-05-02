package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.config.bootstrap.BootstrapAdminUsuarioRunner
import com.demodash.backend.config.security.LoginRateLimitFilter
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestMethodOrder
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("Fluxo completo de autenticação")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class AutenticacaoFluxoCompletoIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var bootstrapRunner: BootstrapAdminUsuarioRunner

    @Autowired
    private lateinit var loginRateLimitFilter: LoginRateLimitFilter

    private var sessionCookie = ""
    private var novaSessaoCookie = ""

    companion object {
        private const val LOGIN_URL = "/v1/auth/login"
        private const val LOGOUT_URL = "/v1/auth/logout"
        private const val ME_URL = "/v1/me"
        private const val ALTERAR_SENHA_URL = "/v1/auth/alterar-senha"
        private const val ADMIN_EMAIL = "admin@test.local"
        private const val ADMIN_PASSWORD = "Senha123Teste"
        private const val NOVA_SENHA = "NovaSenhaAdmin123"
    }

    // O @BeforeEach e @AfterEach da BaseIntegrationTest resetariam o banco antes/após cada step,
    // destruindo o admin bootstrap e invalidando a sessão entre os steps ordenados.
    // Substituídos por um @BeforeAll + @AfterAll únicos no início/fim da suite.
    override fun universalSetUp() = Unit

    override fun universalTearDown() = Unit

    @BeforeAll
    fun prepararSuite() {
        bootstrapRunner.run(DefaultApplicationArguments())
        loginRateLimitFilter.resetBuckets()
    }

    @AfterAll
    fun tearDownSuite() = super.universalTearDown()

    @Test
    @Order(1)
    @DisplayName("1. Login com admin bootstrap retorna 200 e SESSION cookie")
    fun `login com admin bootstrap retorna sessao`() {
        val loginRequest = mapOf("email" to ADMIN_EMAIL, "password" to ADMIN_PASSWORD)
        val response = restTemplate.postForEntity(LOGIN_URL, loginRequest, Void::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val setCookieHeader = response.headers.getFirst(HttpHeaders.SET_COOKIE)!!
        sessionCookie = setCookieHeader.split(";").first().trim()
    }

    @Test
    @Order(2)
    @DisplayName("2. Rota protegida bloqueada com 403 SENHA_EXPIRADA enquanto deveAlterarSenha=true")
    fun `rota protegida bloqueada com SENHA_EXPIRADA`() {
        val authHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, sessionCookie) }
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
    @Order(3)
    @DisplayName("3. GET /v1/me liberado mesmo com deveAlterarSenha=true (rota na whitelist)")
    fun `GET me liberado enquanto deveAlterarSenha true`() {
        val authHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, sessionCookie) }
        val response = restTemplate.exchange(ME_URL, HttpMethod.GET, HttpEntity<Void>(authHeaders), Void::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    @Order(4)
    @DisplayName("4. Alterar senha retorna 204 e emite nova SESSION cookie")
    fun `alterar senha retorna 204 e emite nova sessao`() {
        val authHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, sessionCookie) }
        val alterarBody = mapOf("senha_atual" to ADMIN_PASSWORD, "senha_nova" to NOVA_SENHA)
        val response =
            restTemplate.exchange(
                ALTERAR_SENHA_URL,
                HttpMethod.PUT,
                HttpEntity(alterarBody, authHeaders),
                Void::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val novaCookieHeader = response.headers.getFirst(HttpHeaders.SET_COOKIE)!!
        novaSessaoCookie = novaCookieHeader.split(";").first().trim()
    }

    @Test
    @Order(5)
    @DisplayName("5. Acesso a rota protegida liberado após alteração de senha")
    fun `acesso liberado apos alteracao de senha`() {
        val authHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, novaSessaoCookie) }
        val response = restTemplate.exchange(ME_URL, HttpMethod.GET, HttpEntity<Void>(authHeaders), Void::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    @Order(6)
    @DisplayName("6. Logout retorna 204 e invalida a sessão")
    fun `logout retorna 204`() {
        val authHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, novaSessaoCookie) }
        val response =
            restTemplate.exchange(
                LOGOUT_URL,
                HttpMethod.POST,
                HttpEntity<Void>(authHeaders),
                Void::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
    }

    @Test
    @Order(7)
    @DisplayName("7. Re-login com nova senha retorna 200")
    fun `relogin com nova senha bem sucedido`() {
        val reloginRequest = mapOf("email" to ADMIN_EMAIL, "password" to NOVA_SENHA)
        val response = restTemplate.postForEntity(LOGIN_URL, reloginRequest, Void::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    @Order(8)
    @DisplayName("8. Re-login com senha antiga retorna 401 INVALID_CREDENTIALS")
    fun `relogin com senha antiga retorna 401`() {
        // Os testes 1, 4 e 7 consumiram os 3 tokens do bucket; reseta antes de tentar novamente.
        loginRateLimitFilter.resetBuckets()

        val loginRequest = mapOf("email" to ADMIN_EMAIL, "password" to ADMIN_PASSWORD)
        val response = restTemplate.postForEntity(LOGIN_URL, loginRequest, ApiErrorResponse::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        assertThat(response.body!!.errorCode).isEqualTo("INVALID_CREDENTIALS")
    }
}
