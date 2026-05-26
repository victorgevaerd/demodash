package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.RequestEntity
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class UsuarioControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository

    @MockitoSpyBean
    private lateinit var clock: Clock

    private lateinit var authHeaders: HttpHeaders

    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private val FAKE_INSTANT = Instant.parse("2025-10-22T17:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
        private const val AUTH_EMAIL = "auth.usuario@test.com"
        private const val AUTH_PASSWORD = "authSenha123"
        private const val SEM_PERM_EMAIL = "semperm.usuario@test.com"
        private const val SEM_PERM_PASSWORD = "semPermSenha123"
    }

    private lateinit var semPermissaoHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        whenever(clock.instant()).thenReturn(FAKE_INSTANT)
        whenever(clock.zone).thenReturn(FAKE_ZONE_ID)
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(AUTH_EMAIL)
            it.password.set(AUTH_PASSWORD)
        }
        authHeaders = loginAs(AUTH_EMAIL, AUTH_PASSWORD)

        usuarioFactory.create {
            it.email.set(SEM_PERM_EMAIL)
            it.password.set(SEM_PERM_PASSWORD)
        }
        semPermissaoHeaders = loginAs(SEM_PERM_EMAIL, SEM_PERM_PASSWORD)
    }

    @Nested
    @DisplayName("GET $BASE_URL — Listar usuários paginados")
    inner class ListarUsuarios {
        private val typeRef = object : ParameterizedTypeReference<Map<String, Any>>() {}

        @Test
        @DisplayName("200: Deve retornar página de usuários ativos por padrão")
        fun `deve retornar pagina de usuarios ativos por padrao`() {
            usuarioFactory.create({ it.ativo.set(true) }, 3)
            val inativo = usuarioFactory.create { it.ativo.set(false) }

            val response = restTemplate.exchange(BASE_URL, HttpMethod.GET, HttpEntity<Void>(authHeaders), typeRef)

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            val content = response.body!!["content"] as List<*>
            val ids = content.map { (it as Map<*, *>)["id"] }
            assertThat(ids).doesNotContain(inativo.id.toString())
        }

        @Test
        @DisplayName("200: incluirInativos=true retorna usuários ativos e inativos")
        fun `incluirInativos retorna ativos e inativos`() {
            usuarioFactory.create { it.ativo.set(true) }
            val inativo = usuarioFactory.create { it.ativo.set(false) }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?incluirInativos=true",
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    typeRef,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            val content = response.body!!["content"] as List<*>
            val ids = content.map { (it as Map<*, *>)["id"] }
            assertThat(ids).contains(inativo.id.toString())
        }

        @Test
        @DisplayName("200: Resposta tem shape de página com campos snake_case")
        fun `resposta tem shape de pagina com campos snake case`() {
            usuarioFactory.create()

            val response = restTemplate.exchange(BASE_URL, HttpMethod.GET, HttpEntity<Void>(authHeaders), typeRef)

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).containsKeys("content", "total_pages", "total_elements", "number", "size")
        }

        @Test
        @DisplayName("200: Paginação respeita parâmetros page e size")
        fun `paginacao respeita parametros page e size`() {
            usuarioFactory.create({}, 5)

            val response =
                restTemplate.exchange(
                    "$BASE_URL?page=0&size=2&sort=username,asc",
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    typeRef,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            val content = response.body!!["content"] as List<*>
            assertThat(content).hasSize(2)
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val response =
                restTemplate.exchange(BASE_URL, HttpMethod.GET, HttpEntity.EMPTY, ApiErrorResponse::class.java)
            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Deve retornar Forbidden sem USUARIO:LISTAR")
        fun `deve retornar Forbidden sem USUARIO LISTAR`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermissaoHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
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

            @Test
            @DisplayName("403: Deve retornar Forbidden sem USUARIO:LISTAR")
            fun `deve retornar Forbidden sem USUARIO LISTAR`() {
                val response =
                    restTemplate.exchange(
                        "$BASE_URL/qualquerUsuario",
                        HttpMethod.GET,
                        HttpEntity<Void>(semPermissaoHeaders),
                        ApiErrorResponse::class.java,
                    )
                assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
                assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
            }
        }

        @Nested
        @DisplayName("Método HTTP PATCH")
        inner class PATCH {
            @Test
            @DisplayName("200: Deve atualizar username e email com sucesso")
            fun `deve atualizar username e email com sucesso`() {
                val usuarioOriginal =
                    usuarioFactory.create {
                        it.username.set("userPatch1")
                        it.email.set("patch1@email.com")
                        it.password.set("pass123")
                    }

                val url = "$BASE_URL/${usuarioOriginal.username}"
                val request = AtualizarUsuarioRequest(username = "userPatch1_novo", email = "patch1_novo@email.com")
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
            }

            @Test
            @DisplayName("200: Campo 'password' enviado no JSON deve ser ignorado (não altera a senha)")
            fun `campo password enviado no JSON deve ser ignorado`() {
                val usuarioOriginal =
                    usuarioFactory.create {
                        it.username.set("userPatchPwd")
                        it.email.set("patchPwd@email.com")
                        it.password.set("senhaOriginal@123")
                    }
                val hashOriginal = usuarioRepository.findOneByUsername("userPatchPwd").passwordHash

                val url = "$BASE_URL/${usuarioOriginal.username}"
                val body = mapOf("email" to "patchPwd_novo@email.com", "password" to "tentativaHack@123")
                val requestEntity =
                    RequestEntity
                        .patch(url)
                        .headers(authHeaders)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                val response = restTemplate.exchange(requestEntity, UsuarioResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
                val hashApos = usuarioRepository.findOneByUsername("userPatchPwd").passwordHash
                assertThat(hashApos).isEqualTo(hashOriginal)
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
                val request = AtualizarUsuarioRequest(username = null, email = "patch2_parcial@email.com")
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
                val request = AtualizarUsuarioRequest(username = "userPatch3_novo", email = null)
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
            }

            @Test
            @DisplayName("404: Deve retornar Not Found ao tentar atualizar usuário inexistente")
            fun `deve retornar Not Found ao tentar atualizar usuario inexistente`() {
                val url = "$BASE_URL/usuarioQueNaoExiste"
                val request = AtualizarUsuarioRequest(username = "novo", email = null)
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
                val request = AtualizarUsuarioRequest(username = usuarios[1].username, email = null)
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
                val request = AtualizarUsuarioRequest(username = null, email = usuarios[1].email)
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
                val request = AtualizarUsuarioRequest(username = "novo", email = null)
                val requestEntity = RequestEntity.put(url).headers(authHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED)
                assertThat(response.body!!.errorCode).isEqualTo("METHOD_NOT_ALLOWED")
            }

            @Test
            @DisplayName("403: Deve retornar Forbidden sem USUARIO:EDITAR")
            fun `deve retornar Forbidden sem USUARIO EDITAR`() {
                val request = AtualizarUsuarioRequest(username = "novo", email = null)
                val requestEntity =
                    RequestEntity.patch("$BASE_URL/qualquerUser").headers(semPermissaoHeaders).body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
                assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
            }

            @Test
            @DisplayName("403: Caller não-superuser com USUARIO:EDITAR não pode editar superusuário")
            fun `caller nao-superuser nao pode editar superusuario`() {
                val permEditar = permissionFactory.create { it.nome.set(Permissao.USUARIO_EDITAR.codigo) }
                val roleEditor = roleFactory.create { it.permissions.set(setOf(permEditar)) }
                val editorNaoSuperuser =
                    usuarioFactory.create {
                        it.email.set("editor.ns@test.com")
                        it.password.set("editorSenha123")
                    }
                usuarioFactory.grantRole(editorNaoSuperuser.id, roleEditor.id)
                val editorHeaders = loginAs("editor.ns@test.com", "editorSenha123")

                val superusuarioAlvo =
                    usuarioFactory.create {
                        it.superuser.set(true)
                        it.username.set("superusuarioAlvo")
                    }
                val request = AtualizarUsuarioRequest(username = "outro", email = null)
                val requestEntity =
                    RequestEntity
                        .patch("$BASE_URL/${superusuarioAlvo.username}")
                        .headers(editorHeaders)
                        .body(request)
                val response = restTemplate.exchange(requestEntity, ApiErrorResponse::class.java)

                assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
                assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
            }
        }
    }
}
