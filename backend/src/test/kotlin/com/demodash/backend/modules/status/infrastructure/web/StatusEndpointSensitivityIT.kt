package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.config.BaseIntegrationTest
import com.fasterxml.jackson.databind.ObjectMapper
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

@DisplayName("GET /v1/health/status — filtragem @SensitiveField")
class StatusEndpointSensitivityIT : BaseIntegrationTest() {
    companion object {
        private const val STATUS_URL = "/v1/health/status"
        private const val SUPERUSER_EMAIL = "super@test.com"
        private const val SUPERUSER_PASSWORD = "superSenha@123"
        private const val COMUM_EMAIL = "comum@test.com"
        private const val COMUM_PASSWORD = "comumSenha@123"

        private val CAMPOS_SENSIVEIS_DB = listOf("version", "max_connections", "opened_connections", "latency")
        private val CAMPOS_SENSIVEIS_WS = listOf("provider", "environment", "timezone", "version")
        private val CAMPOS_SENSIVEIS_EMAIL = listOf("provider", "smtp", "http")
    }

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var superuserHeaders: HttpHeaders
    private lateinit var comumHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(SUPERUSER_EMAIL)
            it.password.set(SUPERUSER_PASSWORD)
        }
        superuserHeaders = loginAs(SUPERUSER_EMAIL, SUPERUSER_PASSWORD)

        usuarioFactory.create {
            it.email.set(COMUM_EMAIL)
            it.password.set(COMUM_PASSWORD)
        }
        comumHeaders = loginAs(COMUM_EMAIL, COMUM_PASSWORD)
    }

    private fun getStatusJson(headers: HttpHeaders? = null): Map<*, *> {
        val entity = if (headers != null) HttpEntity<Void>(headers) else HttpEntity.EMPTY
        val response =
            restTemplate.exchange(STATUS_URL, HttpMethod.GET, entity, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        return objectMapper.readValue(response.body!!, Map::class.java)
    }

    @Nested
    @DisplayName("Anônimo (sem sessão)")
    inner class Anonimo {
        @Test
        @DisplayName("200: Endpoint permanece público")
        fun `endpoint permanece publico`() {
            val response =
                restTemplate.exchange(STATUS_URL, HttpMethod.GET, HttpEntity.EMPTY, String::class.java)
            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("200: Campos status sempre presentes em database, webserver e email")
        fun `campos publicos sempre presentes`() {
            val body = getStatusJson()

            @Suppress("UNCHECKED_CAST")
            val deps = body["dependencies"] as Map<*, *>
            assertThat((deps["database"] as Map<*, *>).containsKey("status")).isTrue()
            assertThat((deps["webserver"] as Map<*, *>).containsKey("status")).isTrue()
            assertThat((deps["email"] as Map<*, *>).containsKey("status")).isTrue()
        }

        @Test
        @DisplayName("200: Campos sensíveis de database ausentes do JSON para anônimo")
        fun `campos sensiveis database ausentes para anonimo`() {
            val body = getStatusJson()

            @Suppress("UNCHECKED_CAST")
            val db = (body["dependencies"] as Map<*, *>)["database"] as Map<*, *>
            CAMPOS_SENSIVEIS_DB.forEach { campo ->
                assertThat(db.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para anônimo")
                    .isFalse()
            }
        }

        @Test
        @DisplayName("200: Campos sensíveis de webserver ausentes do JSON para anônimo")
        fun `campos sensiveis webserver ausentes para anonimo`() {
            val body = getStatusJson()

            @Suppress("UNCHECKED_CAST")
            val ws = (body["dependencies"] as Map<*, *>)["webserver"] as Map<*, *>
            CAMPOS_SENSIVEIS_WS.forEach { campo ->
                assertThat(ws.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para anônimo")
                    .isFalse()
            }
        }

        @Test
        @DisplayName("200: Campos sensíveis de email ausentes do JSON para anônimo")
        fun `campos sensiveis email ausentes para anonimo`() {
            val body = getStatusJson()

            @Suppress("UNCHECKED_CAST")
            val email = (body["dependencies"] as Map<*, *>)["email"] as Map<*, *>
            CAMPOS_SENSIVEIS_EMAIL.forEach { campo ->
                assertThat(email.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para anônimo")
                    .isFalse()
            }
        }
    }

    @Nested
    @DisplayName("Usuário autenticado sem superuser")
    inner class AutenticadoSemSuperuser {
        @Test
        @DisplayName("200: Campos sensíveis ausentes do JSON para usuário comum")
        fun `campos sensiveis ausentes para usuario comum`() {
            val body = getStatusJson(comumHeaders)

            @Suppress("UNCHECKED_CAST")
            val deps = body["dependencies"] as Map<*, *>
            val db = deps["database"] as Map<*, *>
            val ws = deps["webserver"] as Map<*, *>
            val email = deps["email"] as Map<*, *>

            CAMPOS_SENSIVEIS_DB.forEach { campo ->
                assertThat(db.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para usuário comum")
                    .isFalse()
            }
            CAMPOS_SENSIVEIS_WS.forEach { campo ->
                assertThat(ws.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para usuário comum")
                    .isFalse()
            }
            CAMPOS_SENSIVEIS_EMAIL.forEach { campo ->
                assertThat(email.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para usuário comum")
                    .isFalse()
            }
        }
    }

    @Nested
    @DisplayName("Superuser autenticado")
    inner class SuperuserAutenticado {
        @Test
        @DisplayName("200: Campos sensíveis presentes no JSON para superuser")
        fun `campos sensiveis presentes para superuser`() {
            val body = getStatusJson(superuserHeaders)

            @Suppress("UNCHECKED_CAST")
            val deps = body["dependencies"] as Map<*, *>
            val db = deps["database"] as Map<*, *>
            val ws = deps["webserver"] as Map<*, *>
            val email = deps["email"] as Map<*, *>

            CAMPOS_SENSIVEIS_DB.forEach { campo ->
                assertThat(db.containsKey(campo))
                    .`as`("campo '$campo' deveria estar presente para superuser")
                    .isTrue()
            }
            CAMPOS_SENSIVEIS_WS.forEach { campo ->
                assertThat(ws.containsKey(campo))
                    .`as`("campo '$campo' deveria estar presente para superuser")
                    .isTrue()
            }
            CAMPOS_SENSIVEIS_EMAIL.forEach { campo ->
                assertThat(email.containsKey(campo))
                    .`as`("campo '$campo' deveria estar presente para superuser")
                    .isTrue()
            }
        }
    }
}
