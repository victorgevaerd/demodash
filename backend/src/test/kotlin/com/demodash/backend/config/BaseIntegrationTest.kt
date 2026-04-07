package com.demodash.backend.config

import com.demodash.backend.annotation.IntegrationTest
import com.demodash.backend.common.util.DatabaseCleaner
import com.demodash.backend.config.security.LoginRateLimitFilter
import com.demodash.backend.modules.usuario.factory.UsuarioFactory
import org.junit.jupiter.api.AfterEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpHeaders
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource

@IntegrationTest
abstract class BaseIntegrationTest {
    @Autowired
    protected lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var databaseCleaner: DatabaseCleaner

    @Autowired
    protected lateinit var usuarioFactory: UsuarioFactory

    @Autowired
    private lateinit var loginRateLimitFilter: LoginRateLimitFilter

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun registerTestProperties(registry: DynamicPropertyRegistry) {
            registry.add("app.env.provider") { "provider-test" }
        }
    }

    @AfterEach
    fun universalTearDown() {
        databaseCleaner.resetDatabase()
        // Reseta os buckets do rate limiter para garantir isolamento entre testes.
        // O LoginRateLimitFilter é singleton, então sem isso os buckets do teste anterior
        // contaminam o próximo (especialmente quando capacity é reduzida para testes).
        loginRateLimitFilter.resetBuckets()
    }

    /**
     * Realiza login com as credenciais fornecidas e retorna um [HttpHeaders] com o cookie
     * SESSION pronto para ser usado nas requisições subsequentes.
     */
    protected fun loginAs(
        email: String,
        password: String,
    ): HttpHeaders {
        val loginRequest = mapOf("email" to email, "password" to password)
        val response = restTemplate.postForEntity("/v1/auth/login", loginRequest, Void::class.java)
        val setCookieHeader = response.headers.getFirst(HttpHeaders.SET_COOKIE) ?: ""
        val sessionCookie = setCookieHeader.split(";").first().trim()
        return HttpHeaders().apply { add(HttpHeaders.COOKIE, sessionCookie) }
    }
}
