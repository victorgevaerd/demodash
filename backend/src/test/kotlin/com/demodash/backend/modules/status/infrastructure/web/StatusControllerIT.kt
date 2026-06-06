package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.status.infrastructure.web.dto.SystemStatusResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.boot.info.BuildProperties
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class StatusControllerIT : BaseIntegrationTest() {
    @MockitoBean
    private lateinit var mockBuildProperties: BuildProperties

    @MockitoSpyBean
    private lateinit var clock: Clock

    companion object {
        private val FAKE_INSTANT = Instant.parse("2025-10-22T17:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
        private const val SUPERUSER_EMAIL = "status-super@test.com"
        private const val SUPERUSER_PASSWORD = "superSenha@123"
    }

    private lateinit var superuserHeaders: HttpHeaders

    @BeforeEach
    fun setupMocks() {
        whenever(mockBuildProperties.version).thenReturn("test-version")
        whenever(clock.instant()).thenReturn(FAKE_INSTANT)
        whenever(clock.zone).thenReturn(FAKE_ZONE_ID)

        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(SUPERUSER_EMAIL)
            it.password.set(SUPERUSER_PASSWORD)
        }
        superuserHeaders = loginAs(SUPERUSER_EMAIL, SUPERUSER_PASSWORD)
    }

    @Nested
    @DisplayName("Usuário Anônimo")
    inner class UsuarioAnonimo {
        @Nested
        @DisplayName("Método HTTP GET")
        inner class GET {
            @Test
            fun `Recuperando status do sistema atual`() {
                val response = restTemplate.getForEntity("/v1/health/status", SystemStatusResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

                assertThat(response.body)
                    .isNotNull()
                    .satisfies({ body ->
                        assertThat(body!!.updatedAt).isEqualTo(FAKE_INSTANT.atZone(FAKE_ZONE_ID))

                        assertThat(body.dependencies.database).isNotNull().satisfies(
                            { db ->
                                assertThat(db.status).isEqualTo("healthy")
                                assertThat(db.version).isNull()
                                assertThat(db.maxConnections).isNull()
                                assertThat(db.openedConnections).isNull()
                            },
                        )
                        assertThat(body.dependencies.webserver).isNotNull().satisfies({ webserver ->
                            assertThat(webserver.status).isEqualTo("healthy")
                            assertThat(webserver.provider).isNull()
                            assertThat(webserver.environment).isNull()
                            assertThat(webserver.timezone).isNull()
                            assertThat(webserver.version).isNull()
                        })
                        assertThat(body.dependencies.email).isNotNull().satisfies({ email ->
                            assertThat(email.status).isIn("healthy", "unhealthy")
                            assertThat(email.provider).isNull()
                            assertThat(email.smtp).isNull()
                            assertThat(email.http).isNull()
                        })
                    })
            }
        }

        @Nested
        @DisplayName("Método HTTP POST")
        inner class POST {
            @Test
            fun `Recuperando status do sistema atual`() {
                val response = restTemplate.postForEntity("/v1/health/status", null, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED)

                assertThat(response.body)
                    .isNotNull()
                    .satisfies({ body ->
                        assertThat(body!!.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED.value())
                        assertThat(body.errorCode).isEqualTo("METHOD_NOT_ALLOWED")
                        assertThat(body.message).isEqualTo("O método HTTP (POST) não é suportado para este recurso.")
                        assertThat(
                            body.userAction,
                        ).isEqualTo(
                            "Esta ação não é permitida para o recurso solicitado. Consulte a documentação da API para verificar os métodos HTTP válidos.",
                        )
                        assertThat(body.details).isNull()
                    })
            }
        }
    }

    @Nested
    @DisplayName("Superuser autenticado")
    inner class SuperuserAutenticado {
        @Nested
        @DisplayName("Método HTTP GET")
        inner class GET {
            @Test
            fun `Recuperando status completo do sistema`() {
                val response =
                    restTemplate.exchange(
                        "/v1/health/status",
                        HttpMethod.GET,
                        HttpEntity<Void>(superuserHeaders),
                        SystemStatusResponse::class.java,
                    )

                assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

                assertThat(response.body)
                    .isNotNull()
                    .satisfies({ body ->
                        assertThat(body!!.updatedAt).isEqualTo(FAKE_INSTANT.atZone(FAKE_ZONE_ID))

                        assertThat(body.dependencies.database).isNotNull().satisfies(
                            { db ->
                                assertThat(db.status).isEqualTo("healthy")
                                assertThat(db.version).isEqualTo("17.0")
                                assertThat(db.maxConnections).isGreaterThan(0)
                                assertThat(db.openedConnections).isGreaterThanOrEqualTo(0)
                                assertThat(db.openedConnections!!).isLessThanOrEqualTo(db.maxConnections!!)
                            },
                        )
                        assertThat(body.dependencies.webserver).isNotNull().satisfies({ webserver ->
                            assertThat(webserver.status).isEqualTo("healthy")
                            assertThat(webserver.provider).isEqualTo("provider-test")
                            assertThat(webserver.environment?.split(", ")).contains("integration-test")
                            assertThat(webserver.timezone).isEqualTo("UTC")
                            assertThat(webserver.version).isEqualTo("test-version")
                        })
                        assertThat(body.dependencies.email).isNotNull().satisfies({ email ->
                            assertThat(email.status).isIn("healthy", "unhealthy")
                            assertThat(email.provider).isEqualTo("smtp")
                            assertThat(email.smtp).isNotNull()
                            assertThat(email.smtp?.host).isNotBlank()
                            assertThat(email.smtp?.port).isGreaterThan(0)
                            assertThat(email.http).isNull()
                        })
                    })
            }
        }
    }
}
