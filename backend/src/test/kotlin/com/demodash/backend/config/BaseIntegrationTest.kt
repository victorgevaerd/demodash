package com.demodash.backend.config

import com.demodash.backend.annotation.IntegrationTest
import com.demodash.backend.common.util.DatabaseCleaner
import com.demodash.backend.common.util.MailpitTestClient
import com.demodash.backend.config.security.AtivacaoRateLimitFilter
import com.demodash.backend.config.security.LoginRateLimitFilter
import com.demodash.backend.config.security.ResetSenhaRateLimitFilter
import com.demodash.backend.modules.membro.factory.MembroFactory
import com.demodash.backend.modules.role.factory.PermissionFactory
import com.demodash.backend.modules.role.factory.RoleFactory
import com.demodash.backend.modules.usuario.factory.UsuarioFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpHeaders
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait

@IntegrationTest
abstract class BaseIntegrationTest {
    @Autowired
    protected lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var databaseCleaner: DatabaseCleaner

    @Autowired
    protected lateinit var usuarioFactory: UsuarioFactory

    @Autowired
    protected lateinit var membroFactory: MembroFactory

    @Autowired
    protected lateinit var roleFactory: RoleFactory

    @Autowired
    protected lateinit var permissionFactory: PermissionFactory

    @Autowired
    private lateinit var loginRateLimitFilter: LoginRateLimitFilter

    @Autowired
    private lateinit var ativacaoRateLimitFilter: AtivacaoRateLimitFilter

    @Autowired
    private lateinit var resetSenhaRateLimitFilter: ResetSenhaRateLimitFilter

    // Instanciado com host/port do container para não depender do companion object diretamente.
    protected val mailpitTestClient: MailpitTestClient by lazy {
        MailpitTestClient(mailpit.host, mailpit.getMappedPort(8025))
    }

    companion object {
        // Lembre-se de manter esta imagem sincronizada com a do compose.yaml (serviço 'mailpit').
        const val MAILPIT_IMAGE = "axllent/mailpit:v1.20.6"

        // Não usar @Container aqui: a extensão @Testcontainers para e reinicia o container
        // entre test classes, gerando novos mapeamentos de porta e invalidando as
        // propriedades já bound em MailProperties. O start manual + Ryuk garante um único
        // container estável durante toda a suíte.
        @JvmStatic
        val mailpit: GenericContainer<*> =
            GenericContainer(MAILPIT_IMAGE)
                .withExposedPorts(1025, 8025)
                // Aguarda até que tanto o SMTP (1025) quanto a API HTTP (8025)
                // estejam aceitando conexões TCP antes de liberar o container.
                .waitingFor(Wait.forListeningPorts(1025, 8025))
                .also { it.start() }

        @DynamicPropertySource
        @JvmStatic
        fun registerTestProperties(registry: DynamicPropertyRegistry) {
            registry.add("app.env.provider") { "provider-test" }
            registry.add("app.mail.smtp.host") { mailpit.host }
            registry.add("app.mail.smtp.port") { mailpit.getMappedPort(1025) }
        }
    }

    /**
     * Sobrescreva como `false` em ITs que dependem de estado preservado entre @Test
     * (ex.: fluxos sequenciais com @Order). Padrão é `true`.
     */
    protected open val resetEntreTestes: Boolean = true

    @BeforeEach
    open fun universalSetUp() {
        if (resetEntreTestes) databaseCleaner.resetDatabase()
        loginRateLimitFilter.resetBuckets()
        ativacaoRateLimitFilter.resetBuckets()
        resetSenhaRateLimitFilter.resetBuckets()
    }

    @AfterEach
    open fun universalTearDown() {
        databaseCleaner.resetDatabase()
        // Reseta os buckets do rate limiter para garantir isolamento entre testes.
        // O LoginRateLimitFilter é singleton, então sem isso os buckets do teste anterior
        // contaminam o próximo (especialmente quando capacity é reduzida para testes).
        loginRateLimitFilter.resetBuckets()
        ativacaoRateLimitFilter.resetBuckets()
        resetSenhaRateLimitFilter.resetBuckets()
        mailpitTestClient.limparCaixaDeEntrada()
    }

    protected fun resetLoginBuckets() = loginRateLimitFilter.resetBuckets()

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
