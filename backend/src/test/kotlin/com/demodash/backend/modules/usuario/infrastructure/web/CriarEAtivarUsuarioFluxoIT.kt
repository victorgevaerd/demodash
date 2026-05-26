package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.config.bootstrap.BootstrapAdminUsuarioRunner
import com.demodash.backend.config.security.LoginRateLimitFilter
import com.demodash.backend.modules.ativacao.infrastructure.web.dto.AtivarContaRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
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
import java.time.LocalDate
import java.util.UUID

@DisplayName("Fluxo completo: criar e ativar usuário")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class CriarEAtivarUsuarioFluxoIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var bootstrapRunner: BootstrapAdminUsuarioRunner

    @Autowired
    private lateinit var loginRateLimitFilter: LoginRateLimitFilter

    companion object {
        private const val ADMIN_EMAIL = "admin@test.local"
        private const val ADMIN_PASSWORD = "Senha123Teste"
        private const val ADMIN_NOVA_SENHA = "AdminNovaSenha123"
        private const val NOVO_EMAIL = "novomembro@test.com"
        private const val NOVO_PASSWORD_FRACO = "fraco"
        private const val NOVO_PASSWORD_VALIDO = "senhaValida123"
    }

    override val resetEntreTestes: Boolean = false

    override fun universalTearDown() = Unit

    private var adminCookie = ""
    private var tokenAtivacao = ""
    private var novoUsuarioCookie = ""
    private var novoUsername = ""
    private lateinit var tesoureiroRoleId: UUID

    @BeforeAll
    fun prepararSuite() {
        bootstrapRunner.run(DefaultApplicationArguments())
        tesoureiroRoleId = roleFactory.create { it.nome.set("Tesoureiro") }.id
        loginRateLimitFilter.resetBuckets()
    }

    @AfterAll
    fun tearDownSuite() = super.universalTearDown()

    @Test
    @Order(1)
    @DisplayName("1. Admin altera senha e obtém sessão válida")
    fun `admin altera senha e obtem sessao valida`() {
        val loginResp =
            restTemplate.postForEntity(
                "/v1/auth/login",
                mapOf("email" to ADMIN_EMAIL, "password" to ADMIN_PASSWORD),
                Void::class.java,
            )
        assertThat(loginResp.statusCode).isEqualTo(HttpStatus.OK)
        val rawLoginCookie = loginResp.headers.getFirst(HttpHeaders.SET_COOKIE)!!
        val loginCookie = rawLoginCookie.split(";").first().trim()

        val alterarHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, loginCookie) }
        val alterarResp =
            restTemplate.exchange(
                "/v1/auth/alterar-senha",
                HttpMethod.PUT,
                HttpEntity(
                    mapOf("senha_atual" to ADMIN_PASSWORD, "senha_nova" to ADMIN_NOVA_SENHA),
                    alterarHeaders,
                ),
                Void::class.java,
            )
        assertThat(alterarResp.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        val rawAdminCookie = alterarResp.headers.getFirst(HttpHeaders.SET_COOKIE)!!
        adminCookie = rawAdminCookie.split(";").first().trim()
    }

    @Test
    @Order(2)
    @DisplayName("2. Admin cria novo usuário — 201")
    fun `admin cria novo usuario`() {
        val adminHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, adminCookie) }

        mailpitTestClient.limparCaixaDeEntrada()
        val criarRequest =
            CriarUsuarioRequest(
                username = "novomembro",
                email = NOVO_EMAIL,
                nome = "Novo Membro",
                idDeMolay = "DM0001",
                dataNascimento = LocalDate.of(2000, 3, 15),
                dataIniciacao = LocalDate.of(2018, 6, 1),
                dataElevacao = null,
                roleIds = setOf(tesoureiroRoleId),
            )
        val criarResp =
            restTemplate.exchange(
                "/v1/usuarios",
                HttpMethod.POST,
                HttpEntity(criarRequest, adminHeaders),
                UsuarioResponse::class.java,
            )

        assertThat(criarResp.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(criarResp.body!!.ativo).isFalse()
        novoUsername = criarResp.body!!.username
    }

    @Test
    @Order(3)
    @DisplayName("3. Login do novo usuário retorna 403 ACCOUNT_RESTRICTED (conta inativa)")
    fun `login do novo usuario retorna ACCOUNT_RESTRICTED`() {
        loginRateLimitFilter.resetBuckets()
        val response =
            restTemplate.postForEntity(
                "/v1/auth/login",
                mapOf("email" to NOVO_EMAIL, "password" to "qualquerSenha123"),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCOUNT_RESTRICTED")
    }

    @Test
    @Order(4)
    @DisplayName("4. Extrai token de ativação do email enviado")
    fun `extrai token de ativacao do email`() {
        val email = mailpitTestClient.aguardarUltimaMensagem()!!
        val detalhe = mailpitTestClient.buscarMensagem(email.id)
        tokenAtivacao =
            Regex("token=([A-Za-z0-9_-]+)")
                .find(detalhe.text)!!
                .groupValues[1]

        assertThat(tokenAtivacao).isNotBlank()
    }

    @Test
    @Order(5)
    @DisplayName("5. Senha fraca na ativação retorna 400")
    fun `senha fraca na ativacao retorna 400`() {
        val response =
            restTemplate.postForEntity(
                "/v1/auth/ativar-conta",
                AtivarContaRequest(token = tokenAtivacao, senha = NOVO_PASSWORD_FRACO),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @Order(6)
    @DisplayName("6. Senha válida na ativação retorna 204")
    fun `senha valida na ativacao retorna 204`() {
        val response =
            restTemplate.postForEntity(
                "/v1/auth/ativar-conta",
                AtivarContaRequest(token = tokenAtivacao, senha = NOVO_PASSWORD_VALIDO),
                Void::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
    }

    @Test
    @Order(7)
    @DisplayName("7. Reutilizar o mesmo token retorna 400 TOKEN_INVALIDO")
    fun `reutilizar token retorna TOKEN_INVALIDO`() {
        val response =
            restTemplate.postForEntity(
                "/v1/auth/ativar-conta",
                AtivarContaRequest(token = tokenAtivacao, senha = NOVO_PASSWORD_VALIDO),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
        assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
    }

    @Test
    @Order(8)
    @DisplayName("8. Novo usuário faz login e GET /v1/me retorna superuser=false e ativo=true")
    fun `novo usuario faz login e me retorna dados corretos`() {
        loginRateLimitFilter.resetBuckets()
        val loginResp =
            restTemplate.postForEntity(
                "/v1/auth/login",
                mapOf("email" to NOVO_EMAIL, "password" to NOVO_PASSWORD_VALIDO),
                Void::class.java,
            )
        assertThat(loginResp.statusCode).isEqualTo(HttpStatus.OK)
        val rawNovoUsuarioCookie = loginResp.headers.getFirst(HttpHeaders.SET_COOKIE)!!
        novoUsuarioCookie = rawNovoUsuarioCookie.split(";").first().trim()

        val meHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, novoUsuarioCookie) }
        val meResp =
            restTemplate.exchange("/v1/me", HttpMethod.GET, HttpEntity<Void>(meHeaders), MeResponse::class.java)

        assertThat(meResp.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(meResp.body!!.superuser).isFalse()
        assertThat(meResp.body!!.ativo).isTrue()
        assertThat(meResp.body!!.deveAlterarSenha).isFalse()
    }

    @Test
    @Order(9)
    @DisplayName("9. Admin reenviar ativação para usuário já ativo retorna 409 USUARIO_JA_ATIVO")
    fun `reenviar ativacao para usuario ja ativo retorna 409`() {
        val adminHeaders = HttpHeaders().apply { add(HttpHeaders.COOKIE, adminCookie) }
        val response =
            restTemplate.exchange(
                "/v1/usuarios/$novoUsername/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
        assertThat(response.body!!.errorCode).isEqualTo("USUARIO_JA_ATIVO")
    }
}
