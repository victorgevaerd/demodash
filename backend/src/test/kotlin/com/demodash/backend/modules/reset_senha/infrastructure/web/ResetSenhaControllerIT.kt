package com.demodash.backend.modules.reset_senha.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.infrastructure.web.dto.ConsumirResetSenhaRequest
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
import org.springframework.jdbc.core.JdbcTemplate

@DisplayName("ResetSenha — endpoints admin e público")
class ResetSenhaControllerIT : BaseIntegrationTest() {
    companion object {
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "adminSenha123"
        private const val MEMBRO_EMAIL = "membro@test.com"
        private const val MEMBRO_USERNAME = "membro"
        private const val CALLER_EMAIL = "caller.reset@test.com"
        private const val CALLER_PASSWORD = "callerSenha123"
    }

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    private lateinit var adminHeaders: HttpHeaders
    private lateinit var membroSemPermissaoHeaders: HttpHeaders
    private lateinit var callerHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(ADMIN_EMAIL)
            it.password.set(ADMIN_PASSWORD)
        }
        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)

        usuarioFactory.create {
            it.username.set(MEMBRO_USERNAME)
            it.email.set(MEMBRO_EMAIL)
            it.password.set("membroSenha123")
        }

        usuarioFactory.create {
            it.email.set("semperm@test.com")
            it.password.set("sempermSenha123")
        }
        membroSemPermissaoHeaders = loginAs("semperm@test.com", "sempermSenha123")

        val permResetar = permissionFactory.create { it.nome.set(Permissao.USUARIO_RESETAR_SENHA.codigo) }
        val roleResetar = roleFactory.create { it.permissions.set(setOf(permResetar)) }
        val callerUsuario =
            usuarioFactory.create {
                it.email.set(CALLER_EMAIL)
                it.password.set(CALLER_PASSWORD)
            }
        usuarioFactory.grantRole(callerUsuario.id, roleResetar.id)
        callerHeaders = loginAs(CALLER_EMAIL, CALLER_PASSWORD)

        mailpitTestClient.limparCaixaDeEntrada()
    }

    @Nested
    @DisplayName("POST /v1/usuarios/{username}/resetar-senha — endpoint admin")
    inner class AdminEndpoint {
        @Test
        @DisplayName("204: Superuser pode solicitar reset para usuário existente e ativo")
        fun `superuser solicita reset com sucesso`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$MEMBRO_USERNAME/resetar-senha",
                    HttpMethod.POST,
                    HttpEntity<Void>(adminHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("204: Resposta unificada para usuário inexistente (anti-enumeração)")
        fun `usuario inexistente retorna 204 unificado`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/usuario-que-nao-existe/resetar-senha",
                    HttpMethod.POST,
                    HttpEntity<Void>(adminHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("401: Não autenticado recebe 401")
        fun `nao autenticado recebe 401`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$MEMBRO_USERNAME/resetar-senha",
                    HttpMethod.POST,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Usuário sem USUARIO:RESETAR_SENHA recebe 403")
        fun `usuario sem permissao recebe 403`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$MEMBRO_USERNAME/resetar-senha",
                    HttpMethod.POST,
                    HttpEntity<Void>(membroSemPermissaoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("403: Caller não-superuser com USUARIO:RESETAR_SENHA não pode resetar superusuário")
        fun `nao-superuser nao pode resetar senha de superusuario`() {
            val superusuarioAlvo =
                usuarioFactory.create {
                    it.superuser.set(true)
                }

            val response =
                restTemplate.exchange(
                    "/v1/usuarios/${superusuarioAlvo.username}/resetar-senha",
                    HttpMethod.POST,
                    HttpEntity<Void>(callerHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }

        @Test
        @DisplayName("204: Admin solicita reset — email enviado com token")
        fun `admin solicita reset e email e enviado`() {
            restTemplate.exchange(
                "/v1/usuarios/$MEMBRO_USERNAME/resetar-senha",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                Void::class.java,
            )

            val msg = mailpitTestClient.aguardarUltimaMensagem()
            assertThat(msg).isNotNull()
            val detalhe = mailpitTestClient.buscarMensagem(msg!!.id)
            assertThat(detalhe.text).contains("resetar-senha?token=")
        }
    }

    @Nested
    @DisplayName("POST /v1/auth/resetar-senha — endpoint público")
    inner class PublicoEndpoint {
        private lateinit var tokenClaro: String

        @BeforeEach
        fun dispararReset() {
            restTemplate.exchange(
                "/v1/usuarios/$MEMBRO_USERNAME/resetar-senha",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                Void::class.java,
            )
            val msg = mailpitTestClient.aguardarUltimaMensagem()!!
            val detalhe = mailpitTestClient.buscarMensagem(msg.id)
            tokenClaro =
                Regex("token=([A-Za-z0-9_-]+)")
                    .find(detalhe.text)!!
                    .groupValues[1]
            mailpitTestClient.limparCaixaDeEntrada()
        }

        @Test
        @DisplayName("204: Token válido redefine senha")
        fun `token valido redefine senha`() {
            val response =
                restTemplate.postForEntity(
                    "/v1/auth/resetar-senha",
                    ConsumirResetSenhaRequest(token = tokenClaro, senhaNova = "novaSenha@123"),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            val hash =
                jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM demodash.TB_TOKENS_RESET_SENHA WHERE TOKEN_HASH = ? AND USADO_EM IS NOT NULL",
                    Int::class.java,
                    TokenResetSenha.sha256hex(tokenClaro),
                )!!
            assertThat(hash).isEqualTo(1)
        }

        @Test
        @DisplayName("400: Token inexistente retorna TOKEN_INVALIDO")
        fun `token inexistente retorna TOKEN_INVALIDO`() {
            val response =
                restTemplate.postForEntity(
                    "/v1/auth/resetar-senha",
                    ConsumirResetSenhaRequest(token = "token-que-nao-existe", senhaNova = "novaSenha@123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }

        @Test
        @DisplayName("400: Token expirado retorna TOKEN_INVALIDO")
        fun `token expirado retorna TOKEN_INVALIDO`() {
            val hash = TokenResetSenha.sha256hex(tokenClaro)
            jdbcTemplate.update(
                "UPDATE demodash.TB_TOKENS_RESET_SENHA SET EXPIRA_EM = NOW() - INTERVAL '1 hour' WHERE TOKEN_HASH = ?",
                hash,
            )

            val response =
                restTemplate.postForEntity(
                    "/v1/auth/resetar-senha",
                    ConsumirResetSenhaRequest(token = tokenClaro, senhaNova = "novaSenha@123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }

        @Test
        @DisplayName("400: Token já utilizado retorna TOKEN_INVALIDO")
        fun `token ja utilizado retorna TOKEN_INVALIDO`() {
            restTemplate.postForEntity(
                "/v1/auth/resetar-senha",
                ConsumirResetSenhaRequest(token = tokenClaro, senhaNova = "novaSenha@123"),
                Void::class.java,
            )

            val response =
                restTemplate.postForEntity(
                    "/v1/auth/resetar-senha",
                    ConsumirResetSenhaRequest(token = tokenClaro, senhaNova = "outraSenha@123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }

        @Test
        @DisplayName("400: Senha fraca retorna SENHA_FRACA")
        fun `senha fraca retorna SENHA_FRACA`() {
            val response =
                restTemplate.postForEntity(
                    "/v1/auth/resetar-senha",
                    ConsumirResetSenhaRequest(token = tokenClaro, senhaNova = "fraca"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("SENHA_FRACA")
        }

        @Test
        @DisplayName("204: Após redefinição, login com nova senha funciona")
        fun `apos reset login com nova senha funciona`() {
            restTemplate.postForEntity(
                "/v1/auth/resetar-senha",
                ConsumirResetSenhaRequest(token = tokenClaro, senhaNova = "novaSenha@123"),
                Void::class.java,
            )

            val loginResponse =
                restTemplate.postForEntity(
                    "/v1/auth/login",
                    mapOf("email" to MEMBRO_EMAIL, "password" to "novaSenha@123"),
                    Void::class.java,
                )
            assertThat(loginResponse.statusCode).isEqualTo(HttpStatus.OK)
        }
    }
}
