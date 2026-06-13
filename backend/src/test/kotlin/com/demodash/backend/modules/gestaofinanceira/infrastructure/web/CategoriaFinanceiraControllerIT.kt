package com.demodash.backend.modules.gestaofinanceira.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.factory.CategoriaFinanceiraFactory
import com.demodash.backend.modules.gestaofinanceira.factory.TransacaoFactory
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.CategoriaResponse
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
import java.util.UUID

@DisplayName("GET|POST|PUT|DELETE /v1/financeiro/categorias")
class CategoriaFinanceiraControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var categoriaFinanceiraFactory: CategoriaFinanceiraFactory

    @Autowired
    private lateinit var transacaoFactory: TransacaoFactory

    companion object {
        private const val BASE_URL = "/v1/financeiro/categorias"
    }

    private lateinit var leitorHeaders: HttpHeaders
    private lateinit var criadorHeaders: HttpHeaders
    private lateinit var editorHeaders: HttpHeaders
    private lateinit var deletorHeaders: HttpHeaders
    private lateinit var semPermHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        val permLer = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_LER_TUDO.codigo) }
        val permCriar = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_CATEGORIA_CRIAR.codigo) }
        val permEditar = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_CATEGORIA_EDITAR.codigo) }
        val permDeletar = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_CATEGORIA_DELETAR.codigo) }

        fun criarComPerms(
            email: String,
            password: String,
            perms: Set<com.demodash.backend.modules.role.domain.model.Permission>,
        ): HttpHeaders {
            val usuario =
                usuarioFactory.create {
                    it.email.set(email)
                    it.password.set(password)
                }
            val role = roleFactory.create { it.permissions.set(perms) }
            usuarioFactory.grantRole(usuario.id, role.id)
            return loginAs(email, password)
        }

        leitorHeaders = criarComPerms("leitor-cat@test.com", "senhaLeitor123", setOf(permLer))
        criadorHeaders = criarComPerms("criador-cat@test.com", "senhaCriador123", setOf(permLer, permCriar))
        editorHeaders = criarComPerms("editor-cat@test.com", "senhaEditor123", setOf(permLer, permEditar))
        resetLoginBuckets()
        deletorHeaders = criarComPerms("deletor-cat@test.com", "senhaDeletor123", setOf(permLer, permDeletar))

        usuarioFactory.create {
            it.email.set("semperm-cat@test.com")
            it.password.set("semPermSenha123")
        }
        semPermHeaders = loginAs("semperm-cat@test.com", "semPermSenha123")
    }

    private fun criarCategoriaRequest(
        nome: String = "Evento",
        tipo: TipoTransacao = TipoTransacao.ENTRADA,
        descricao: String? = null,
    ) = mapOf("nome" to nome, "tipo" to tipo.name, "descricao" to descricao)

    private fun editarCategoriaRequest(
        nome: String = "Evento Editado",
        descricao: String? = null,
    ) = mapOf("nome" to nome, "descricao" to descricao)

    @Nested
    @DisplayName("POST $BASE_URL")
    inner class Criar {
        @Test
        @DisplayName("Deve criar categoria com 201 quando caller tem FINANCEIRO:CATEGORIA_CRIAR")
        fun `deve criar categoria com sucesso`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarCategoriaRequest("Patrocínio"), criadorHeaders),
                    CategoriaResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.nome).isEqualTo("Patrocínio")
            assertThat(response.body!!.tipo).isEqualTo(TipoTransacao.ENTRADA)
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:CATEGORIA_CRIAR")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarCategoriaRequest("Sem Permissão"), semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 409 ao criar categoria com nome duplicado no mesmo tipo")
        fun `deve retornar 409 para nome duplicado no mesmo tipo`() {
            restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                HttpEntity(criarCategoriaRequest("Duplicada", TipoTransacao.ENTRADA), criadorHeaders),
                CategoriaResponse::class.java,
            )

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarCategoriaRequest("duplicada", TipoTransacao.ENTRADA), criadorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("CATEGORIA_NOME_DUPLICADO")
        }

        @Test
        @DisplayName("Deve permitir o mesmo nome em tipos diferentes")
        fun `deve permitir mesmo nome em tipos diferentes`() {
            restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                HttpEntity(criarCategoriaRequest("Diversos", TipoTransacao.ENTRADA), criadorHeaders),
                CategoriaResponse::class.java,
            )

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarCategoriaRequest("Diversos", TipoTransacao.SAIDA), criadorHeaders),
                    CategoriaResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        }

        @Test
        @DisplayName("Deve retornar 400 para nome em branco")
        fun `deve retornar 400 para nome em branco`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarCategoriaRequest(nome = ""), criadorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
        }
    }

    @Nested
    @DisplayName("GET $BASE_URL")
    inner class Listar {
        @Test
        @DisplayName("Deve listar categorias com 200 filtrando por tipo")
        fun `deve listar categorias filtrando por tipo`() {
            categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.ENTRADA) }
            categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.SAIDA) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?tipo=ENTRADA",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<List<CategoriaResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.map { it.tipo }).allMatch { it == TipoTransacao.ENTRADA }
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
    }

    @Nested
    @DisplayName("GET $BASE_URL/{id}")
    inner class Consultar {
        @Test
        @DisplayName("Deve retornar categoria com 200")
        fun `deve consultar categoria com sucesso`() {
            val categoria = categoriaFinanceiraFactory.create()

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${categoria.id}",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    CategoriaResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.id).isEqualTo(categoria.id)
        }

        @Test
        @DisplayName("Deve retornar 404 para categoria inexistente")
        fun `deve retornar 404 para categoria inexistente`() {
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
    @DisplayName("PUT $BASE_URL/{id}")
    inner class Editar {
        @Test
        @DisplayName("Deve editar nome e descrição com 200, mantendo o tipo")
        fun `deve editar categoria com sucesso`() {
            val categoria = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.SAIDA) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${categoria.id}",
                    HttpMethod.PUT,
                    HttpEntity(editarCategoriaRequest("Nome Editado", "Nova descrição"), editorHeaders),
                    CategoriaResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.nome).isEqualTo("Nome Editado")
            assertThat(response.body!!.descricao).isEqualTo("Nova descrição")
            assertThat(response.body!!.tipo).isEqualTo(TipoTransacao.SAIDA)
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:CATEGORIA_EDITAR")
        fun `deve retornar 403 sem permissao`() {
            val categoria = categoriaFinanceiraFactory.create()

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${categoria.id}",
                    HttpMethod.PUT,
                    HttpEntity(editarCategoriaRequest(), semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 409 ao editar para nome já existente no mesmo tipo")
        fun `deve retornar 409 ao editar para nome ja existente`() {
            categoriaFinanceiraFactory.create {
                it.nome.set("Alpha")
                it.tipo.set(TipoTransacao.ENTRADA)
            }
            val beta =
                categoriaFinanceiraFactory.create {
                    it.nome.set("Beta")
                    it.tipo.set(TipoTransacao.ENTRADA)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${beta.id}",
                    HttpMethod.PUT,
                    HttpEntity(editarCategoriaRequest("Alpha", null), editorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("CATEGORIA_NOME_DUPLICADO")
        }

        @Test
        @DisplayName("Deve retornar 404 ao editar categoria inexistente")
        fun `deve retornar 404 ao editar categoria inexistente`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/${UUID.randomUUID()}",
                    HttpMethod.PUT,
                    HttpEntity(editarCategoriaRequest(), editorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }
    }

    @Nested
    @DisplayName("DELETE $BASE_URL/{id}")
    inner class Excluir {
        @Test
        @DisplayName("Deve excluir categoria com 204")
        fun `deve excluir categoria com sucesso`() {
            val categoria = categoriaFinanceiraFactory.create()

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${categoria.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(deletorHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:CATEGORIA_DELETAR")
        fun `deve retornar 403 sem permissao`() {
            val categoria = categoriaFinanceiraFactory.create()

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${categoria.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 404 ao excluir categoria inexistente")
        fun `deve retornar 404 ao excluir categoria inexistente`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/${UUID.randomUUID()}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(deletorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("Deve retornar 409 ao excluir categoria vinculada a transações")
        fun `deve retornar 409 ao excluir categoria em uso`() {
            val categoria = categoriaFinanceiraFactory.create { it.tipo.set(TipoTransacao.ENTRADA) }
            val registrador = usuarioFactory.create()
            transacaoFactory.create {
                it.categoria.set(categoria)
                it.registradoPorId.set(registrador.id)
            }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${categoria.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(deletorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_CONFLICT")
        }
    }
}
