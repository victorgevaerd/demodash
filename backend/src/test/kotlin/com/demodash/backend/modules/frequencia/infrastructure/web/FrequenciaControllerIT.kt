package com.demodash.backend.modules.frequencia.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.calendario.factory.EventoFactory
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.HistoricoFrequenciaMembroResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ItemChamadaEventoResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ItemPresencaRequest
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.RegistrarPresencasRequest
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

/**
 * Testes de integração dos controllers de Frequência.
 *
 * Layout de usuários (4 logins — limite de rate-limit em ITs é 4/60s):
 *   registrador → FREQUENCIA:REGISTRAR          → PUT chamada, GET chamada
 *   leTodos     → FREQUENCIA:LER_TODOS           → GET /membros, GET /membros/{id}
 *   autenticado → sem permissões extras          → GET /me, e também serve para testes 403
 *   superuser   → superuser=true (membroId null) → GET /me retorna 409
 */
@DisplayName("Frequência — Controllers IT")
class FrequenciaControllerIT : BaseIntegrationTest() {
    @Autowired private lateinit var eventoFactory: EventoFactory

    // Headers para cada tipo de usuário
    private lateinit var registradorHeaders: HttpHeaders
    private lateinit var leTodosHeaders: HttpHeaders
    private lateinit var autenticadoHeaders: HttpHeaders
    private lateinit var superuserHeaders: HttpHeaders

    // IDs relevantes
    private lateinit var registradorMembroId: UUID
    private lateinit var registradorUsuarioId: UUID
    private lateinit var autenticadoMembroId: UUID

    @BeforeEach
    fun setup() {
        val permRegistrar = permissionFactory.create { it.nome.set(Permissao.FREQUENCIA_REGISTRAR.codigo) }
        val permLeTodos = permissionFactory.create { it.nome.set(Permissao.FREQUENCIA_LER_TODOS.codigo) }

        // Login 1: registrador (FREQUENCIA:REGISTRAR)
        usuarioFactory
            .create {
                it.email.set("registrador@test.com")
                it.password.set("senhaReg123")
            }.also { u ->
                registradorUsuarioId = u.id
                registradorMembroId = u.membroId!!
                val role = roleFactory.create { it.permissions.set(setOf(permRegistrar)) }
                usuarioFactory.grantRole(u.id, role.id)
            }
        registradorHeaders = loginAs("registrador@test.com", "senhaReg123")

        // Login 2: lê todos (FREQUENCIA:LER_TODOS)
        usuarioFactory
            .create {
                it.email.set("letodos@test.com")
                it.password.set("senhaLer123")
            }.also { u ->
                val role = roleFactory.create { it.permissions.set(setOf(permLeTodos)) }
                usuarioFactory.grantRole(u.id, role.id)
            }
        leTodosHeaders = loginAs("letodos@test.com", "senhaLer123")

        // Login 3: autenticado simples (sem permissões extras — para /me e também para testes 403)
        usuarioFactory
            .create {
                it.email.set("autenticado@test.com")
                it.password.set("senhaAut123")
            }.also { u ->
                autenticadoMembroId = u.membroId!!
            }
        autenticadoHeaders = loginAs("autenticado@test.com", "senhaAut123")

        // Login 4: superuser (membroId = null — para testar /me com superuser)
        usuarioFactory.create {
            it.email.set("super@test.com")
            it.password.set("senhaSuper123")
            it.superuser.set(true)
        }
        superuserHeaders = loginAs("super@test.com", "senhaSuper123")
    }

    @Nested
    @DisplayName("GET /v1/calendario/eventos/{eventoId}/frequencia")
    inner class ConsultarChamadaEvento {
        @Test
        @DisplayName("Deve retornar lista de membros com status de presença quando registrador consulta")
        fun `deve retornar chamada quando registrador consulta`() {
            val evento = eventoFactory.create { it.criadoPorId.set(registradorUsuarioId) }

            val response =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${evento.id}/frequencia",
                    HttpMethod.GET,
                    HttpEntity<Void>(registradorHeaders),
                    object : ParameterizedTypeReference<List<ItemChamadaEventoResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).isNotNull()
        }

        @Test
        @DisplayName("Deve retornar 404 quando evento não existe")
        fun `deve retornar 404 quando evento nao existe`() {
            val response =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${UUID.randomUUID()}/frequencia",
                    HttpMethod.GET,
                    HttpEntity<Void>(registradorHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller não tem permissão de frequência")
        fun `deve retornar 403 sem permissao de frequencia`() {
            val evento = eventoFactory.create { it.criadoPorId.set(registradorUsuarioId) }

            val response =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${evento.id}/frequencia",
                    HttpMethod.GET,
                    HttpEntity<Void>(autenticadoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("PUT /v1/calendario/eventos/{eventoId}/frequencia")
    inner class RegistrarPresencas {
        @Test
        @DisplayName("Deve registrar presenças com 204 quando registrador envia chamada")
        fun `deve registrar presencas com sucesso`() {
            val evento = eventoFactory.create { it.criadoPorId.set(registradorUsuarioId) }

            val request =
                RegistrarPresencasRequest(
                    presencas =
                        listOf(
                            ItemPresencaRequest(membroId = registradorMembroId, presente = true),
                        ),
                )

            val response =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${evento.id}/frequencia",
                    HttpMethod.PUT,
                    HttpEntity(request, registradorHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("Deve atualizar registro existente (upsert idempotente)")
        fun `deve atualizar registro existente upsert idempotente`() {
            val evento =
                eventoFactory.create {
                    it.criadoPorId.set(registradorUsuarioId)
                    it.criadoPorMembroId.set(registradorMembroId)
                }
            val request = RegistrarPresencasRequest(presencas = listOf(ItemPresencaRequest(registradorMembroId, true)))

            // Primeira chamada — cria
            restTemplate.exchange(
                "/v1/calendario/eventos/${evento.id}/frequencia",
                HttpMethod.PUT,
                HttpEntity(request, registradorHeaders),
                Void::class.java,
            )

            // Segunda chamada — atualiza
            val segundoRequest =
                RegistrarPresencasRequest(presencas = listOf(ItemPresencaRequest(registradorMembroId, false)))
            val response =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${evento.id}/frequencia",
                    HttpMethod.PUT,
                    HttpEntity(segundoRequest, registradorHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            // Verificar que a presença foi atualizada para false
            val chamada =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${evento.id}/frequencia",
                    HttpMethod.GET,
                    HttpEntity<Void>(registradorHeaders),
                    object : ParameterizedTypeReference<List<ItemChamadaEventoResponse>>() {},
                )
            val item = chamada.body!!.find { it.membroId == registradorMembroId }
            assertThat(item?.presente).isFalse()
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller não tem FREQUENCIA:REGISTRAR")
        fun `deve retornar 403 sem permissao registrar`() {
            val evento = eventoFactory.create { it.criadoPorId.set(registradorUsuarioId) }
            val request =
                RegistrarPresencasRequest(presencas = listOf(ItemPresencaRequest(UUID.randomUUID(), true)))

            val response =
                restTemplate.exchange(
                    "/v1/calendario/eventos/${evento.id}/frequencia",
                    HttpMethod.PUT,
                    HttpEntity(request, autenticadoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET /v1/frequencia/me")
    inner class MinhaFrequencia {
        @Test
        @DisplayName("Deve retornar histórico do membro autenticado")
        fun `deve retornar historico do membro autenticado`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/me",
                    HttpMethod.GET,
                    HttpEntity<Void>(autenticadoHeaders),
                    HistoricoFrequenciaMembroResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.membroId).isEqualTo(autenticadoMembroId)
            assertThat(response.body!!.totalRegistros).isEqualTo(0L)
            assertThat(response.body!!.percentual).isEqualTo(0.0)
        }

        @Test
        @DisplayName("Deve retornar 409 (SUPERUSER_SEM_MEMBRO) quando superuser chama /me")
        fun `deve retornar 409 quando superuser chama me`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/me",
                    HttpMethod.GET,
                    HttpEntity<Void>(superuserHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("SUPERUSER_SEM_MEMBRO")
        }
    }

    @Nested
    @DisplayName("GET /v1/frequencia/membros")
    inner class ListarFrequenciaMembros {
        @Test
        @DisplayName("Deve listar resumo de frequência quando caller tem FREQUENCIA:LER_TODOS")
        fun `deve listar resumo de frequencia com sucesso`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/membros",
                    HttpMethod.GET,
                    HttpEntity<Void>(leTodosHeaders),
                    String::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller não tem FREQUENCIA:LER_TODOS")
        fun `deve retornar 403 sem permissao ler todos`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/membros",
                    HttpMethod.GET,
                    HttpEntity<Void>(autenticadoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET /v1/frequencia/membros/{membroId}")
    inner class ConsultarFrequenciaMembro {
        @Test
        @DisplayName("Deve retornar histórico de membro específico quando caller tem FREQUENCIA:LER_TODOS")
        fun `deve retornar historico de membro especifico`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/membros/$autenticadoMembroId",
                    HttpMethod.GET,
                    HttpEntity<Void>(leTodosHeaders),
                    HistoricoFrequenciaMembroResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.membroId).isEqualTo(autenticadoMembroId)
        }

        @Test
        @DisplayName("Deve retornar 404 quando membro não existe")
        fun `deve retornar 404 quando membro nao existe`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/membros/${UUID.randomUUID()}",
                    HttpMethod.GET,
                    HttpEntity<Void>(leTodosHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("Deve retornar 403 quando caller não tem FREQUENCIA:LER_TODOS")
        fun `deve retornar 403 sem permissao ler todos`() {
            val response =
                restTemplate.exchange(
                    "/v1/frequencia/membros/$autenticadoMembroId",
                    HttpMethod.GET,
                    HttpEntity<Void>(autenticadoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }
}
