package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.RequestEntity
import org.springframework.test.context.bean.override.mockito.MockitoBean
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class UsuarioControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository

    @Autowired
    private lateinit var passwordEncoderPort: PasswordEncoderPort

    @MockitoBean
    private lateinit var clock: Clock

    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private val FAKE_INSTANT = Instant.parse("2025-10-22T17:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
    }

    @BeforeEach
    fun setupMocks() {
        whenever(clock.instant()).thenReturn(FAKE_INSTANT)
        whenever(clock.zone).thenReturn(FAKE_ZONE_ID)
    }

    @Nested
    @DisplayName("Usuário Anônimo")
    inner class UsuarioAnonimo {
        @Nested
        @DisplayName("Rota: $BASE_URL")
        inner class RotaBase {
            @Nested
            @DisplayName("Método HTTP POST")
            inner class POST {
                @Test
                @DisplayName("201: Deve criar um novo usuário com sucesso")
                fun `deve criar um novo usuario com sucesso`() {
                    val requestBody =
                        CriarUsuarioRequest(
                            username = "testUser",
                            email = "test@user.com",
                            password = "plainPassword123",
                        )

                    val response = restTemplate.postForEntity(BASE_URL, requestBody, UsuarioResponse::class.java)

                    assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)

                    assertThat(response.body).isNotNull.satisfies({ body ->
                        assertThat(body!!.id).isNotNull()
                        assertThat(body.username).isEqualTo("testUser")
                        assertThat(body.email).isEqualTo("test@user.com")
                        assertThat(body.createdAt).isNotNull()
                        assertThat(body.updatedAt).isEqualTo(body.createdAt)
                    })

                    val usuariosNoDb = usuarioRepository.findAll()
                    assertThat(usuariosNoDb).hasSize(1)
                    assertThat(usuariosNoDb[0].username).isEqualTo("testUser")
                    assertThat(passwordEncoderPort.matches(requestBody.password, usuariosNoDb[0].passwordHash)).isTrue
                }

                @Test
                @DisplayName("409: Deve retornar erro de conflito se o username já existir (case-insensitive)")
                fun `deve retornar erro de conflito se o username ja existir (case-insensitive)`() {
                    // Cria um usuário inicial ("testUser")
                    `deve criar um novo usuario com sucesso`()

                    val requestBody =
                        CriarUsuarioRequest(
                            username = "TESTUSER", // Username com case diferente
                            email = "outro@email.com",
                            password = "novaSenha",
                        )

                    val response = restTemplate.postForEntity(BASE_URL, requestBody, ApiErrorResponse::class.java)

                    assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
                    assertThat(response.body).isNotNull.satisfies({ body ->
                        assertThat(body!!.statusCode).isEqualTo(409)
                        assertThat(body.errorCode).isEqualTo("RESOURCE_CONFLICT")
                        assertThat(body.message).isEqualTo("Username 'TESTUSER' já está em uso.")
                    })

                    val usuariosNoDb = usuarioRepository.findAll()
                    assertThat(usuariosNoDb).hasSize(1)
                }

                @Test
                @DisplayName("409: Deve retornar erro de conflito se o email já existir (case-insensitive)")
                fun `deve retornar erro de conflito se o email ja existir (case-insensitive)`() {
                    // Cria um usuário inicial ("test@user.com")
                    `deve criar um novo usuario com sucesso`()

                    val requestBody =
                        CriarUsuarioRequest(
                            username = "outroUser",
                            email = "TEST@USER.COM", // Email com case diferente
                            password = "novaSenha",
                        )

                    val response = restTemplate.postForEntity(BASE_URL, requestBody, ApiErrorResponse::class.java)

                    assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
                    assertThat(response.body).isNotNull.satisfies({ body ->
                        assertThat(body!!.statusCode).isEqualTo(409)
                        assertThat(body.errorCode).isEqualTo("RESOURCE_CONFLICT")
                        assertThat(body.message).isEqualTo("Email 'TEST@USER.COM' já está em uso.")
                    })

                    val usuariosNoDb = usuarioRepository.findAll()
                    assertThat(usuariosNoDb).hasSize(1)
                }
            }

            @Nested
            @DisplayName("Método HTTP PUT")
            inner class PUT {
                @Test
                @DisplayName("405: Deve retornar erro de método não permitido")
                fun `deve retornar erro de metodo nao permitido`() {
                    val requestBody =
                        CriarUsuarioRequest(
                            username = "testUser",
                            email = "test@user.com",
                            password = "plainPassword123",
                        )
                    val requestEntity = RequestEntity.put(BASE_URL).body(requestBody)

                    val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                    assertThat(response.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED)
                    assertThat(response.body).isNotNull.satisfies({ body ->
                        assertThat(body!!.statusCode).isEqualTo(405)
                        assertThat(body.errorCode).isEqualTo("METHOD_NOT_ALLOWED")
                        assertThat(body.message).contains("não é suportado")
                    })
                }
            }
        }

        @Nested
        @DisplayName("Rota: $BASE_URL/{username}")
        inner class RotaUsername {
            @Nested
            @DisplayName("Método HTTP GET")
            inner class GET {
                @Test
                @DisplayName("200: Deve retornar um usuário existente (case-insensitive)")
                fun `deve retornar um usuario existente (case-insensitive)`() {
                    // Cria um usuário inicial ("testUser")
                    val requestBody =
                        CriarUsuarioRequest(
                            username = "testUser",
                            email = "test@user.com",
                            password = "plainPassword123",
                        )
                    val responsePost = restTemplate.postForEntity(BASE_URL, requestBody, UsuarioResponse::class.java)
                    val usuarioCriado = responsePost.body!!

                    val responseGet =
                        restTemplate.getForEntity(
                            "$BASE_URL/TESTUSER", // Busca case-insensitive
                            UsuarioResponse::class.java,
                        )

                    assertThat(responseGet.statusCode).isEqualTo(HttpStatus.OK)
                    assertThat(responseGet.body).isNotNull.satisfies({ body ->
                        assertThat(body!!.id).isEqualTo(usuarioCriado.id)
                        assertThat(body.username).isEqualTo("testUser")
                        assertThat(body.email).isEqualTo("test@user.com")
                        val expectedCreatedAt = usuarioCriado.createdAt.truncatedTo(ChronoUnit.MICROS)
                        val expectedUpdatedAt = usuarioCriado.updatedAt.truncatedTo(ChronoUnit.MICROS)
                        assertThat(body.createdAt).isEqualTo(expectedCreatedAt)
                        assertThat(body.updatedAt).isEqualTo(expectedUpdatedAt)
                    })

                    val usuario = usuarioRepository.findByUsername("testUser")!!
                    assertThat(passwordEncoderPort.matches(requestBody.password, usuario.passwordHash)).isTrue
                }

                @Test
                @DisplayName("404: Deve retornar Not Found se o usuário não existir")
                fun `deve retornar Not Found se o usuario nao existir`() {
                    val usernameInexistente = "usuarioFantasma"

                    val responseGet =
                        restTemplate.getForEntity(
                            "$BASE_URL/$usernameInexistente",
                            ApiErrorResponse::class.java,
                        )

                    assertThat(responseGet.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
                    assertThat(responseGet.body).isNotNull.satisfies({ body ->
                        assertThat(body!!.statusCode).isEqualTo(404)
                        assertThat(body.errorCode).isEqualTo("RESOURCE_NOT_FOUND")
                        assertThat(
                            body.message,
                        ).isEqualTo("Recurso 'Usuário' com identificador 'usuarioFantasma' não foi encontrado.")
                    })
                }
            }
        }
    }
}
