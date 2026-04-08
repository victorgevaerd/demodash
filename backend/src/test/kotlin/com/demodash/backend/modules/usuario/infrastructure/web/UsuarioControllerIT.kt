package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.domain.repository.UsuarioRepository
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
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

    private lateinit var authHeaders: HttpHeaders

    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private val FAKE_INSTANT = Instant.parse("2025-10-22T17:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
        private const val AUTH_EMAIL = "auth.usuario@test.com"
        private const val AUTH_PASSWORD = "authSenha123"
    }

    @BeforeEach
    fun setup() {
        whenever(clock.instant()).thenReturn(FAKE_INSTANT)
        whenever(clock.zone).thenReturn(FAKE_ZONE_ID)
        usuarioFactory.create {
            it.email.set(AUTH_EMAIL)
            it.password.set(AUTH_PASSWORD)
        }
        authHeaders = loginAs(AUTH_EMAIL, AUTH_PASSWORD)
    }

    @Nested
    @DisplayName("Rota Base: $BASE_URL")
    inner class RotaBase {
        @Nested
        @DisplayName("Método HTTP POST")
        inner class POST {
            @Test
            @DisplayName("201: Deve criar um novo usuário com sucesso")
            fun `deve criar um novo usuario com sucesso`() {
                val request =
                    CriarUsuarioRequest(
                        username = "novoUserPost",
                        email = "novo.post@email.com",
                        password = "senha123",
                    )
                val response =
                    restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        HttpEntity(request, authHeaders),
                        UsuarioResponse::class.java,
                    )

                assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
                assertThat(response.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.id).isNotNull()
                    assertThat(body.username).isEqualTo("novoUserPost")
                    assertThat(body.email).isEqualTo("novo.post@email.com")
                    assertThat(body.createdAt).isNotNull
                    assertThat(body.updatedAt).isEqualTo(body.createdAt)
                })

                val usuariosNoDb = usuarioRepository.findAll()
                // +1 pelo usuário de autenticação criado em setup()
                assertThat(usuariosNoDb).hasSize(2)
                val novoUsuario = usuariosNoDb.first { it.username == "novoUserPost" }
                val correctPasswordMatch = passwordEncoderPort.matches(request.password, novoUsuario.passwordHash)
                val incorrectPasswordMatch = passwordEncoderPort.matches("senhaIncorreta", novoUsuario.passwordHash)
                assertThat(correctPasswordMatch).isTrue
                assertThat(incorrectPasswordMatch).isFalse
            }

            @Test
            @DisplayName("401: Deve retornar Unauthorized para requisição sem autenticação")
            fun `deve retornar Unauthorized para requisicao sem autenticacao`() {
                val request = CriarUsuarioRequest("qualquerUser", "qualquer@email.com", "senha123")
                val response = restTemplate.postForEntity(BASE_URL, request, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
                assertThat(response.body!!.errorCode).isEqualTo("UNAUTHORIZED")
            }

            @Test
            @DisplayName(
                "409: Deve retornar conflito ao tentar criar usuário com username duplicado (case-insensitive)",
            )
            fun `deve retornar conflito ao tentar criar usuario com username duplicado (case-insensitive)`() {
                usuarioFactory.create {
                    it.username.set("usuarioConflitoUser")
                }

                val request = CriarUsuarioRequest("USUARIOCONFLITOUSER", "outro.email@email.com", "pass2")
                val response =
                    restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        HttpEntity(request, authHeaders),
                        ApiErrorResponse::class.java,
                    )

                assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
                assertThat(response.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.errorCode).isEqualTo("RESOURCE_CONFLICT")
                    assertThat(body.message).contains("USUARIOCONFLITOUSER")
                    assertThat(body.userAction).contains("nome de usuário")
                })
            }

            @Test
            @DisplayName("409: Deve retornar conflito ao tentar criar usuário com email duplicado (case-insensitive)")
            fun `deve retornar conflito ao tentar criar usuario com email duplicado (case-insensitive)`() {
                usuarioFactory.create {
                    it.email.set("conflito.email@email.com")
                }

                val request = CriarUsuarioRequest("outroUser", "CONFLITO.EMAIL@EMAIL.COM", "pass2")
                val response =
                    restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        HttpEntity(request, authHeaders),
                        ApiErrorResponse::class.java,
                    )

                assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
                assertThat(response.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.errorCode).isEqualTo("RESOURCE_CONFLICT")
                    assertThat(body.message).contains("CONFLITO.EMAIL@EMAIL.COM")
                    assertThat(body.userAction).contains("e-mail")
                })
            }
        }
    }

    @Nested
    @DisplayName("Rota Username: $BASE_URL/{username}")
    inner class RotaUsername {
        @Nested
        @DisplayName("Método HTTP GET")
        inner class GET {
            @Test
            @DisplayName("200: Deve retornar um usuário existente (case-insensitive)")
            fun `deve retornar um usuario existente (case-insensitive)`() {
                val usuarioCriado =
                    usuarioFactory.create {
                        it.username.set("testUserGet")
                        it.password.set("plainPassword123")
                    }

                val url = "$BASE_URL/TESTUSERGET"
                val responseGet =
                    restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        HttpEntity<Void>(authHeaders),
                        UsuarioResponse::class.java,
                    )

                assertThat(responseGet.statusCode).isEqualTo(HttpStatus.OK)
                assertThat(responseGet.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.id).isEqualTo(usuarioCriado.id)
                    assertThat(body.username).isEqualTo(usuarioCriado.username)
                    assertThat(body.email).isEqualTo(usuarioCriado.email)

                    val expectedCreatedAt = usuarioCriado.createdAt.truncatedTo(ChronoUnit.MICROS)
                    val expectedUpdatedAt = usuarioCriado.updatedAt.truncatedTo(ChronoUnit.MICROS)

                    assertThat(body.createdAt).isEqualTo(expectedCreatedAt)
                    assertThat(body.updatedAt).isEqualTo(expectedUpdatedAt)

                    val correctPasswordMatch =
                        passwordEncoderPort.matches(
                            "plainPassword123",
                            usuarioCriado.passwordHash,
                        )
                    assertThat(correctPasswordMatch).isTrue
                })
            }

            @Test
            @DisplayName("404: Deve retornar Not Found para usuário inexistente")
            fun `deve retornar Not Found para usuario inexistente`() {
                val url = "$BASE_URL/usuarioQueNaoExiste"
                val responseGet =
                    restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        HttpEntity<Void>(authHeaders),
                        ApiErrorResponse::class.java,
                    )

                assertThat(responseGet.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
                assertThat(responseGet.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.errorCode).isEqualTo("RESOURCE_NOT_FOUND")
                    assertThat(body.message).contains("usuarioQueNaoExiste")
                    assertThat(
                        body.userAction,
                    ).contains("O item que você está tentando acessar não existe ou foi movido.")
                })
            }
        }

        @Nested
        @DisplayName("Método HTTP PATCH")
        inner class PATCH {
            @Test
            @DisplayName("200: Deve atualizar todos os campos (username, email, password) com sucesso")
            fun `deve atualizar todos os campos com sucesso`() {
                val usuarioOriginal =
                    usuarioFactory.create {
                        it.username.set("userPatch1")
                        it.email.set("patch1@email.com")
                        it.password.set("pass123")
                    }

                val url = "$BASE_URL/${usuarioOriginal.username}"
                val request =
                    AtualizarUsuarioRequest(
                        username = "userPatch1_novo",
                        email = "patch1_novo@email.com",
                        password = "novaSenha456",
                    )
                whenever(clock.instant()).thenReturn(FAKE_INSTANT.plusSeconds(10000))
                val requestEntity = RequestEntity.patch(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, UsuarioResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
                assertThat(response.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.id).isEqualTo(usuarioOriginal.id)
                    assertThat(body.username).isEqualTo("userPatch1_novo")
                    assertThat(body.email).isEqualTo("patch1_novo@email.com")
                    val expectedCreatedAt = usuarioOriginal.createdAt.truncatedTo(ChronoUnit.MICROS)
                    assertThat(body.createdAt).isEqualTo(expectedCreatedAt)
                    assertThat(body.updatedAt).isAfter(usuarioOriginal.updatedAt)
                })

                val getAntigo =
                    restTemplate.exchange(
                        "$BASE_URL/userPatch1",
                        HttpMethod.GET,
                        HttpEntity<Void>(authHeaders),
                        ApiErrorResponse::class.java,
                    )
                assertThat(getAntigo.statusCode).isEqualTo(HttpStatus.NOT_FOUND)

                val getNovo =
                    restTemplate.exchange(
                        "$BASE_URL/userPatch1_novo",
                        HttpMethod.GET,
                        HttpEntity<Void>(authHeaders),
                        UsuarioResponse::class.java,
                    )
                assertThat(getNovo.statusCode).isEqualTo(HttpStatus.OK)
                assertThat(getNovo.body!!.id).isEqualTo(usuarioOriginal.id)

                val usuarioNoBd = usuarioRepository.findOneByUsername("userPatch1_novo")
                val correctPasswordMatch = passwordEncoderPort.matches(request.password!!, usuarioNoBd.passwordHash)
                val incorrectPasswordMatch =
                    passwordEncoderPort.matches(
                        usuarioOriginal.passwordHash,
                        usuarioNoBd.passwordHash,
                    )
                assertThat(correctPasswordMatch).isTrue
                assertThat(incorrectPasswordMatch).isFalse
            }

            @Test
            @DisplayName("200: Deve atualizar parcialmente (apenas email)")
            fun `deve atualizar parcialmente (apenas email)`() {
                val usuarioOriginal =
                    usuarioFactory.create {
                        it.username.set("userPatch2")
                        it.email.set("patch2@email.com")
                        it.password.set("pass123")
                    }

                val url = "$BASE_URL/${usuarioOriginal.username}"
                val request =
                    AtualizarUsuarioRequest(
                        username = null,
                        email = "patch2_parcial@email.com",
                        password = null,
                    )
                whenever(clock.instant()).thenReturn(FAKE_INSTANT.plusSeconds(10000))
                val requestEntity = RequestEntity.patch(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, UsuarioResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
                assertThat(response.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.id).isEqualTo(usuarioOriginal.id)
                    assertThat(body.username).isEqualTo("userPatch2")
                    assertThat(body.email).isEqualTo("patch2_parcial@email.com")
                    assertThat(body.updatedAt).isAfter(usuarioOriginal.updatedAt)
                })

                val usuarioNoBd = usuarioRepository.findOneByUsername("userPatch2")
                val correctPasswordMatch = passwordEncoderPort.matches("pass123", usuarioNoBd.passwordHash)
                val incorrectPasswordMatch =
                    passwordEncoderPort.matches(
                        "senhaIncorreta",
                        usuarioNoBd.passwordHash,
                    )
                assertThat(correctPasswordMatch).isTrue
                assertThat(incorrectPasswordMatch).isFalse
            }

            @Test
            @DisplayName("200: Deve atualizar parcialmente (apenas username, com case-insensitivity na URL)")
            fun `deve atualizar parcialmente (apenas username, com case-insensitivity na URL)`() {
                val usuarioOriginal =
                    usuarioFactory.create {
                        it.username.set("userPatch3")
                        it.email.set("patch3@email.com")
                        it.password.set("pass123")
                    }

                val url = "$BASE_URL/USERPATCH3"
                val request = AtualizarUsuarioRequest(username = "userPatch3_novo", email = null, password = null)
                whenever(clock.instant()).thenReturn(FAKE_INSTANT.plusSeconds(10000))
                val requestEntity = RequestEntity.patch(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, UsuarioResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
                assertThat(response.body).isNotNull.satisfies({ body ->
                    assertThat(body!!.id).isEqualTo(usuarioOriginal.id)
                    assertThat(body.username).isEqualTo("userPatch3_novo")
                    assertThat(body.email).isEqualTo("patch3@email.com")
                    assertThat(body.updatedAt).isAfter(usuarioOriginal.updatedAt)
                })

                val usuarioNoBd = usuarioRepository.findOneByUsername("userPatch3_novo")
                val correctPasswordMatch = passwordEncoderPort.matches("pass123", usuarioNoBd.passwordHash)
                val incorrectPasswordMatch =
                    passwordEncoderPort.matches(
                        "senhaIncorreta",
                        usuarioNoBd.passwordHash,
                    )
                assertThat(correctPasswordMatch).isTrue
                assertThat(incorrectPasswordMatch).isFalse
            }

            @Test
            @DisplayName("404: Deve retornar Not Found ao tentar atualizar usuário inexistente")
            fun `deve retornar Not Found ao tentar atualizar usuario inexistente`() {
                val url = "$BASE_URL/usuarioQueNaoExiste"
                val request = AtualizarUsuarioRequest(username = "novo", email = null, password = null)
                val requestEntity = RequestEntity.patch(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
                assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_NOT_FOUND")
                assertThat(response.body!!.message).contains("usuarioQueNaoExiste")
            }

            @Test
            @DisplayName("409: Deve retornar Conflito ao tentar atualizar para um username que já existe")
            fun `deve retornar Conflito ao tentar atualizar para um username que ja existe`() {
                val usuarios =
                    usuarioFactory.create({
                        it.username.set("userPatch")
                        it.email.set("patch@email.com")
                        it.password.set("pass123")
                    }, 2)

                val url = "$BASE_URL/${usuarios[0].username}"
                val request = AtualizarUsuarioRequest(username = usuarios[1].username, email = null, password = null)
                val requestEntity = RequestEntity.patch(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
                assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_CONFLICT")
                assertThat(response.body!!.message).contains(usuarios[1].username)
                assertThat(response.body!!.userAction).contains("nome de usuário")
            }

            @Test
            @DisplayName("409: Deve retornar Conflito ao tentar atualizar para um email que já existe")
            fun `deve retornar Conflito ao tentar atualizar para um email que ja existe`() {
                val usuarios =
                    usuarioFactory.create({
                        it.username.set("userPatch")
                        it.email.set("patch@email.com")
                        it.password.set("pass123")
                    }, 2)

                val url = "$BASE_URL/${usuarios[0].username}"
                val request = AtualizarUsuarioRequest(username = null, email = usuarios[1].email, password = null)
                val requestEntity = RequestEntity.patch(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
                assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_CONFLICT")
                assertThat(response.body!!.message).contains(usuarios[1].email)
                assertThat(response.body!!.userAction).contains("e-mail")
            }

            @Test
            @DisplayName("405: Deve retornar Method Not Allowed para PUT")
            fun `deve retornar Method Not Allowed para PUT`() {
                val url = "$BASE_URL/qualquerUser"
                val request = AtualizarUsuarioRequest(username = "novo", email = null, password = null)
                val requestEntity = RequestEntity.put(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED)
                assertThat(response.body!!.errorCode).isEqualTo("METHOD_NOT_ALLOWED")
            }
        }
    }
}
