package com.demodash.backend.modules.ativacao.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import com.demodash.backend.modules.ativacao.infrastructure.web.dto.AtivarContaRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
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
import java.time.LocalDate

@DisplayName("POST /v1/auth/ativar-conta")
class AtivacaoControllerIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/auth/ativar-conta"
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "adminSenha123"
        private const val NOVO_EMAIL = "novomembro@test.com"
    }

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    private lateinit var adminHeaders: HttpHeaders
    private lateinit var tokenClaro: String

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(ADMIN_EMAIL)
            it.password.set(ADMIN_PASSWORD)
        }
        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)

        val roleTesoureiro = roleFactory.create { it.nome.set("Tesoureiro") }
        val criarRequest =
            CriarUsuarioRequest(
                username = "novomembro",
                email = NOVO_EMAIL,
                nome = "Novo Membro",
                idDeMolay = "DM0001",
                dataNascimento = LocalDate.of(2000, 3, 15),
                dataIniciacao = LocalDate.of(2018, 6, 1),
                dataElevacao = null,
                roleIds = setOf(roleTesoureiro.id),
            )

        mailpitTestClient.limparCaixaDeEntrada()
        restTemplate.exchange(
            "/v1/usuarios",
            HttpMethod.POST,
            HttpEntity(criarRequest, adminHeaders),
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

    @Nested
    @DisplayName("Erros de validação e token inválido")
    inner class Erros {
        @Test
        @DisplayName("400: Deve rejeitar senha com menos de 12 caracteres (Bean Validation)")
        fun `deve rejeitar senha curta`() {
            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = tokenClaro, senha = "Curta1"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDATION_ERROR")
        }

        @Test
        @DisplayName("400: Deve rejeitar senha sem número (validação de negócio)")
        fun `deve rejeitar senha sem numero`() {
            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = tokenClaro, senha = "senhasemnumero"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDACAO")
        }

        @Test
        @DisplayName("400: Deve rejeitar token inexistente")
        fun `deve rejeitar token inexistente`() {
            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = "token-que-nao-existe", senha = "senhaValida123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }

        @Test
        @DisplayName("400: Deve rejeitar token expirado")
        fun `deve rejeitar token expirado`() {
            val hash = TokenAtivacao.sha256hex(tokenClaro)
            jdbcTemplate.update(
                "UPDATE demodash.TB_TOKENS_ATIVACAO SET EXPIRA_EM = NOW() - INTERVAL '1 hour' WHERE TOKEN_HASH = ?",
                hash,
            )

            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = tokenClaro, senha = "senhaValida123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }

        @Test
        @DisplayName("400: Deve rejeitar token já utilizado")
        fun `deve rejeitar token ja utilizado`() {
            restTemplate.postForEntity(
                BASE_URL,
                AtivarContaRequest(token = tokenClaro, senha = "senhaValida123"),
                Void::class.java,
            )

            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = tokenClaro, senha = "senhaValida123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }

        @Test
        @DisplayName("400: Deve rejeitar token invalidado por re-emissão")
        fun `deve rejeitar token invalidado por reemissao`() {
            restTemplate.exchange(
                "/v1/usuarios/novomembro/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                Void::class.java,
            )

            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = tokenClaro, senha = "senhaValida123"),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("TOKEN_INVALIDO")
        }
    }

    @Nested
    @DisplayName("Ativação com sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("204: Token válido ativa conta e marca token como usado")
        fun `token valido ativa conta`() {
            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    AtivarContaRequest(token = tokenClaro, senha = "senhaValida123"),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            val ativosCount =
                jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM demodash.TB_USUARIOS WHERE EMAIL = ? AND ST_ATIVO = TRUE",
                    Int::class.java,
                    NOVO_EMAIL,
                )!!
            assertThat(ativosCount).isEqualTo(1)

            val usadosCount =
                jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM demodash.TB_TOKENS_ATIVACAO WHERE TOKEN_HASH = ? AND USADO_EM IS NOT NULL",
                    Int::class.java,
                    TokenAtivacao.sha256hex(tokenClaro),
                )!!
            assertThat(usadosCount).isEqualTo(1)
        }
    }
}
