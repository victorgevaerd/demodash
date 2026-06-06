package com.demodash.backend.modules.calendario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.factory.EventoFactory
import com.demodash.backend.modules.calendario.infrastructure.web.dto.CriarEventoRequest
import com.demodash.backend.modules.calendario.infrastructure.web.dto.EditarEventoRequest
import com.demodash.backend.modules.calendario.infrastructure.web.dto.EventoResponse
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
import java.time.Instant
import java.util.UUID

@DisplayName("GET|POST|PUT|DELETE /v1/calendario/eventos")
class EventoControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var eventoFactory: EventoFactory

    companion object {
        private const val BASE_URL = "/v1/calendario/eventos"
    }

    /**
     * Usuários e headers criados antes de cada teste.
     *
     * Layout de permissões (4 logins — limite de rate-limit em ITs é 4/60s):
     *   leitor   → CALENDARIO:LER                → 403 em CRIAR/EDITAR/DELETAR
     *   criador  → CALENDARIO:CRIAR + LER
     *   editor   → CALENDARIO:EDITAR + LER
     *   deletor  → CALENDARIO:DELETAR (sem LER!) → 403 no GET/listar
     */
    private lateinit var leitorHeaders: HttpHeaders
    private lateinit var criadorHeaders: HttpHeaders
    private lateinit var editorHeaders: HttpHeaders
    private lateinit var deletorHeaders: HttpHeaders

    private lateinit var criadorId: UUID

    @BeforeEach
    fun setup() {
        val permLer = permissionFactory.create { it.nome.set(Permissao.CALENDARIO_LER.codigo) }
        val permCriar = permissionFactory.create { it.nome.set(Permissao.CALENDARIO_CRIAR.codigo) }
        val permEditar = permissionFactory.create { it.nome.set(Permissao.CALENDARIO_EDITAR.codigo) }
        val permDeletar = permissionFactory.create { it.nome.set(Permissao.CALENDARIO_DELETAR.codigo) }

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

        // Login 1
        leitorHeaders = criarComPerms("leitor@test.com", "senhaLeitor123", setOf(permLer)).second
        // Login 2
        criadorId =
            criarComPerms("criador@test.com", "senhaCriador123", setOf(permCriar, permLer))
                .also { criadorHeaders = it.second }
                .first
        // Login 3
        editorHeaders = criarComPerms("editor@test.com", "senhaEditor123", setOf(permEditar, permLer)).second
        // Login 4 — deletor tem apenas DELETAR (sem LER) para testar 403 no GET
        deletorHeaders = criarComPerms("deletor@test.com", "senhaDeletor123", setOf(permDeletar)).second
    }

    private fun criarRequest(
        dataInicio: Instant = Instant.parse("2026-06-20T19:00:00Z"),
        dataFim: Instant? = null,
    ) = CriarEventoRequest(
        titulo = "Sessão Ordinária",
        descricao = "Reunião mensal",
        tipo = TipoEvento.SESSAO,
        dataInicio = dataInicio,
        dataFim = dataFim,
    )

    @Nested
    @DisplayName("POST /v1/calendario/eventos")
    inner class Criar {
        @Test
        @DisplayName("Deve criar evento com 201 quando caller tem CALENDARIO:CRIAR")
        fun `deve criar evento com sucesso`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(), criadorHeaders),
                    EventoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.titulo).isEqualTo("Sessão Ordinária")
            assertThat(response.body!!.tipo).isEqualTo(TipoEvento.SESSAO)
            assertThat(response.body!!.criadoPorId).isEqualTo(criadorId)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller tem apenas CALENDARIO:LER (sem CRIAR)")
        fun `deve retornar 403 sem permissao criar`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(), leitorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 400 quando data de término é anterior à data de início")
        fun `deve retornar 400 quando dataFim e anterior a dataInicio`() {
            val dataInicio = Instant.parse("2026-06-20T19:00:00Z")
            val dataFim = Instant.parse("2026-06-20T18:00:00Z")

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(dataInicio = dataInicio, dataFim = dataFim), criadorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDACAO")
        }

        @Test
        @DisplayName("Deve retornar 400 quando título está em branco")
        fun `deve retornar 400 quando titulo esta em branco`() {
            val requestInvalido =
                CriarEventoRequest(
                    titulo = "",
                    tipo = TipoEvento.SESSAO,
                    dataInicio = Instant.parse("2026-06-20T19:00:00Z"),
                )

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(requestInvalido, criadorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
        }
    }

    @Nested
    @DisplayName("GET /v1/calendario/eventos")
    inner class Listar {
        @Test
        @DisplayName("Deve listar eventos com 200 para caller com CALENDARIO:LER")
        fun `deve listar eventos com sucesso`() {
            repeat(3) { eventoFactory.create { it.criadoPorId.set(criadorId) } }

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
        @DisplayName("Deve filtrar eventos pelo tipo")
        fun `deve filtrar eventos por tipo`() {
            eventoFactory.create {
                it.criadoPorId.set(criadorId)
                it.tipo.set(TipoEvento.SESSAO)
            }
            eventoFactory.create {
                it.criadoPorId.set(criadorId)
                it.tipo.set(TipoEvento.REUNIAO)
            }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?tipo=SESSAO",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<Map<String, Any>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            assertThat(response.body!!["content"] as List<*>).hasSize(1)
        }

        @Test
        @DisplayName("Deve filtrar eventos pelo intervalo de datas")
        fun `deve filtrar eventos por intervalo de datas`() {
            // Evento dentro do intervalo (junho/2026)
            eventoFactory.create {
                it.criadoPorId.set(criadorId)
                it.dataInicio.set(Instant.parse("2026-06-15T10:00:00Z"))
            }
            // Evento fora do intervalo (julho/2026)
            eventoFactory.create {
                it.criadoPorId.set(criadorId)
                it.dataInicio.set(Instant.parse("2026-07-15T10:00:00Z"))
            }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?de=2026-06-01&ate=2026-06-30",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<Map<String, Any>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            assertThat(response.body!!["content"] as List<*>).hasSize(1)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller não tem CALENDARIO:LER")
        fun `deve retornar 403 sem permissao ler`() {
            // deletorHeaders tem apenas CALENDARIO:DELETAR (sem LER)
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(deletorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET /v1/calendario/eventos/{id}")
    inner class Consultar {
        @Test
        @DisplayName("Deve retornar evento com 200")
        fun `deve consultar evento com sucesso`() {
            val evento = eventoFactory.create { it.criadoPorId.set(criadorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${evento.id}",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    EventoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.id).isEqualTo(evento.id)
        }

        @Test
        @DisplayName("Deve retornar 404 para evento inexistente")
        fun `deve retornar 404 para evento inexistente`() {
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
    @DisplayName("PUT /v1/calendario/eventos/{id}")
    inner class Editar {
        private fun editarRequest(
            titulo: String = "Sessão Ordinária",
            descricao: String? = null,
        ) = EditarEventoRequest(
            titulo = titulo,
            descricao = descricao,
            tipo = TipoEvento.SESSAO,
            dataInicio = Instant.parse("2026-06-20T19:00:00Z"),
        )

        @Test
        @DisplayName("Deve editar evento com 200")
        fun `deve editar evento com sucesso`() {
            val evento = eventoFactory.create { it.criadoPorId.set(criadorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${evento.id}",
                    HttpMethod.PUT,
                    HttpEntity(editarRequest(titulo = "Título Atualizado"), editorHeaders),
                    EventoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.titulo).isEqualTo("Título Atualizado")
        }

        @Test
        @DisplayName("Deve limpar descrição ao enviar null (PUT substitui completamente)")
        fun `deve limpar descricao ao enviar null`() {
            val evento =
                eventoFactory.create {
                    it.criadoPorId.set(criadorId)
                    it.descricao.set("Descrição original")
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${evento.id}",
                    HttpMethod.PUT,
                    HttpEntity(editarRequest(descricao = null), editorHeaders),
                    EventoResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.descricao).isNull()
        }

        @Test
        @DisplayName("Deve retornar 404 ao editar evento inexistente")
        fun `deve retornar 404 ao editar evento inexistente`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/${UUID.randomUUID()}",
                    HttpMethod.PUT,
                    HttpEntity(editarRequest(), editorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller tem apenas CALENDARIO:LER (sem EDITAR)")
        fun `deve retornar 403 sem permissao editar`() {
            val evento = eventoFactory.create { it.criadoPorId.set(criadorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${evento.id}",
                    HttpMethod.PUT,
                    HttpEntity(editarRequest(), leitorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("DELETE /v1/calendario/eventos/{id}")
    inner class Excluir {
        @Test
        @DisplayName("Deve excluir evento com 204")
        fun `deve excluir evento com sucesso`() {
            val evento = eventoFactory.create { it.criadoPorId.set(criadorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${evento.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(deletorHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller tem apenas CALENDARIO:LER (sem DELETAR)")
        fun `deve retornar 403 sem permissao deletar`() {
            val evento = eventoFactory.create { it.criadoPorId.set(criadorId) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${evento.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(leitorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 404 ao excluir evento inexistente")
        fun `deve retornar 404 ao excluir evento inexistente`() {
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
