package com.demodash.backend.modules.gestaofinanceira.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.factory.CategoriaFinanceiraFactory
import com.demodash.backend.modules.gestaofinanceira.factory.TransacaoFactory
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.EditarTransacaoRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.RegistrarTransacaoRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TransacaoResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@DisplayName("GET|POST|PATCH|DELETE /v1/financeiro/transacoes")
class TransacaoControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var transacaoFactory: TransacaoFactory

    @Autowired
    private lateinit var categoriaFinanceiraFactory: CategoriaFinanceiraFactory

    companion object {
        private const val BASE_URL = "/v1/financeiro/transacoes"
    }

    private lateinit var categoriaEntradaId: UUID
    private lateinit var categoriaSaidaId: UUID

    private lateinit var entradaHeaders: HttpHeaders
    private lateinit var saidaHeaders: HttpHeaders
    private lateinit var leitorHeaders: HttpHeaders
    private lateinit var editorHeaders: HttpHeaders
    private lateinit var deletorHeaders: HttpHeaders
    private lateinit var semPermHeaders: HttpHeaders
    private lateinit var superuserHeaders: HttpHeaders

    private lateinit var leitorId: UUID
    private lateinit var editorId: UUID

    @BeforeEach
    fun setup() {
        val permEntrada = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_REGISTRAR_ENTRADA.codigo) }
        val permSaida = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_REGISTRAR_SAIDA.codigo) }
        val permLer = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_LER_TUDO.codigo) }
        val permEditar = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_EDITAR.codigo) }
        val permDeletar = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_DELETAR.codigo) }

        fun criarComPerms(
            email: String,
            password: String,
            perms: Set<com.demodash.backend.modules.role.domain.model.Permission>,
        ): Pair<UUID, HttpHeaders> {
            val usuario =
                usuarioFactory.create {
                    it.email.set(email)
                    it.password.set(password)
                }
            val role = roleFactory.create { it.permissions.set(perms) }
            usuarioFactory.grantRole(usuario.id, role.id)
            return usuario.id to loginAs(email, password)
        }

        entradaHeaders = criarComPerms("entrada@test.com", "senhaEntrada123", setOf(permEntrada)).second
        saidaHeaders = criarComPerms("saida@test.com", "senhaSaida123", setOf(permSaida)).second
        leitorId =
            criarComPerms("leitor@test.com", "senhaLeitor123", setOf(permLer))
                .also { leitorHeaders = it.second }
                .first
        editorId =
            criarComPerms("editor@test.com", "senhaEditor123", setOf(permEditar, permLer))
                .also { editorHeaders = it.second }
                .first
        resetLoginBuckets()
        deletorHeaders = criarComPerms("deletor@test.com", "senhaDeletor123", setOf(permDeletar)).second

        usuarioFactory.create {
            it.email.set("semperm@test.com")
            it.password.set("semPermSenha123")
        }
        semPermHeaders = loginAs("semperm@test.com", "semPermSenha123")

        usuarioFactory.create {
            it.email.set("super@test.com")
            it.password.set("superSenha123")
            it.superuser.set(true)
        }
        superuserHeaders = loginAs("super@test.com", "superSenha123")

        categoriaEntradaId = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.ENTRADA) }.id
        categoriaSaidaId = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.SAIDA) }.id
    }

    private fun registrarRequest(
        tipo: TipoTransacao = TipoTransacao.ENTRADA,
        valor: BigDecimal = BigDecimal("150.00"),
        categoriaId: UUID = if (tipo == TipoTransacao.ENTRADA) categoriaEntradaId else categoriaSaidaId,
    ) = RegistrarTransacaoRequest(
        tipo = tipo,
        categoriaId = categoriaId,
        valor = valor,
        descricao = "Mensalidade do mês",
        data = LocalDate.of(2025, 6, 1),
    )

    @Nested
    @DisplayName("POST /v1/financeiro/transacoes")
    inner class Registrar {
        @Test
        @DisplayName("Deve registrar ENTRADA com 201 quando caller tem FINANCEIRO:REGISTRAR_ENTRADA")
        fun `deve registrar entrada com sucesso`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(registrarRequest(TipoTransacao.ENTRADA), entradaHeaders),
                    TransacaoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.tipo).isEqualTo(TipoTransacao.ENTRADA)
            assertThat(response.body!!.valor).isEqualByComparingTo(BigDecimal("150.00"))
        }

        @Test
        @DisplayName("Deve registrar SAIDA com 201 quando caller tem FINANCEIRO:REGISTRAR_SAIDA")
        fun `deve registrar saida com sucesso`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(registrarRequest(TipoTransacao.SAIDA), saidaHeaders),
                    TransacaoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.tipo).isEqualTo(TipoTransacao.SAIDA)
        }

        @Test
        @DisplayName("Deve registrar transação com 201 quando caller é superuser sem permissão financeira específica")
        fun `deve registrar transacao com sucesso quando caller e superuser`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(registrarRequest(TipoTransacao.SAIDA), superuserHeaders),
                    TransacaoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.tipo).isEqualTo(TipoTransacao.SAIDA)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller tenta SAIDA mas só tem REGISTRAR_ENTRADA")
        fun `deve retornar 403 para tipo incompativel com permissao`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(registrarRequest(TipoTransacao.SAIDA), entradaHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("TIPO_TRANSACAO_NAO_AUTORIZADO")
        }

        @Test
        @DisplayName("Deve retornar 403 sem nenhuma permissão financeira")
        fun `deve retornar 403 sem permissao financeira`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(registrarRequest(), semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 400 para valor inválido (zero)")
        fun `deve retornar 400 para valor invalido`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(registrarRequest(valor = BigDecimal("0.00")), entradaHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
        }
    }

    @Nested
    @DisplayName("GET /v1/financeiro/transacoes")
    inner class Listar {
        @Test
        @DisplayName("Deve listar transações com 200 para caller com FINANCEIRO:LER_TUDO")
        fun `deve listar transacoes com sucesso`() {
            repeat(3) { transacaoFactory.create { it.registradoPorId.set(leitorId) } }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<Map<String, Any>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            assertThat(response.body!!["content"] as List<*>).hasSize(3)
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:LER_TUDO")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve listar transações com 200 ao filtrar por dataInicio e dataFim")
        fun `deve listar transacoes filtrando por intervalo de datas`() {
            transacaoFactory.create {
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2025, 6, 15))
            }
            transacaoFactory.create {
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2025, 7, 15))
            }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?dataInicio=2025-06-01&dataFim=2025-06-30",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<Map<String, Any>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            assertThat(response.body!!["content"] as List<*>).hasSize(1)
        }

        @Test
        @DisplayName("Deve listar transações com 200 ao filtrar por múltiplas categorias")
        fun `deve listar transacoes filtrando por multiplas categorias`() {
            val categoriaA = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.ENTRADA) }
            val categoriaB = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.ENTRADA) }
            val categoriaC = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.ENTRADA) }

            transacaoFactory.create {
                it.registradoPorId.set(leitorId)
                it.categoria.set(categoriaA)
            }
            transacaoFactory.create {
                it.registradoPorId.set(leitorId)
                it.categoria.set(categoriaB)
            }
            transacaoFactory.create {
                it.registradoPorId.set(leitorId)
                it.categoria.set(categoriaC)
            }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?categoria=${categoriaA.id}&categoria=${categoriaB.id}",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<Map<String, Any>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            assertThat(response.body!!["content"] as List<*>).hasSize(2)
        }
    }

    @Nested
    @DisplayName("GET /v1/financeiro/transacoes/{id}")
    inner class Consultar {
        @Test
        @DisplayName("Deve retornar transação com 200")
        fun `deve consultar transacao com sucesso`() {
            val transacao = transacaoFactory.create { it.registradoPorId.set(leitorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${transacao.id}",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    TransacaoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.id).isEqualTo(transacao.id)
        }

        @Test
        @DisplayName("Deve retornar 404 para transação inexistente")
        fun `deve retornar 404 para transacao inexistente`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/${UUID.randomUUID()}",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }
    }

    @Nested
    @DisplayName("PATCH /v1/financeiro/transacoes/{id}")
    inner class Editar {
        @Test
        @DisplayName("Deve editar transação com 200")
        fun `deve editar transacao com sucesso`() {
            val transacao = transacaoFactory.create { it.registradoPorId.set(editorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${transacao.id}",
                    HttpMethod.PATCH,
                    HttpEntity(EditarTransacaoRequest(descricao = "Descrição atualizada"), editorHeaders),
                    TransacaoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.descricao).isEqualTo("Descrição atualizada")
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:EDITAR")
        fun `deve retornar 403 sem permissao`() {
            val transacao = transacaoFactory.create { it.registradoPorId.set(editorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${transacao.id}",
                    HttpMethod.PATCH,
                    HttpEntity(EditarTransacaoRequest(descricao = "nova"), semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("DELETE /v1/financeiro/transacoes/{id}")
    inner class Excluir {
        @Test
        @DisplayName("Deve excluir transação com 204")
        fun `deve excluir transacao com sucesso`() {
            val transacao = transacaoFactory.create { it.registradoPorId.set(editorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${transacao.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(deletorHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:DELETAR")
        fun `deve retornar 403 sem permissao`() {
            val transacao = transacaoFactory.create { it.registradoPorId.set(editorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${transacao.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 404 ao excluir transação inexistente")
        fun `deve retornar 404 ao excluir transacao inexistente`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/${UUID.randomUUID()}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(deletorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }
    }
}
