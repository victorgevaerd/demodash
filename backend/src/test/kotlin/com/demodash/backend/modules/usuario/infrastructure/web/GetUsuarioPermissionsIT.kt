package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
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

@DisplayName("GET /v1/usuarios/{username} — filtragem @SensitiveField por permissão")
class GetUsuarioPermissionsIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private const val SUPERUSER_EMAIL = "super@test.com"
        private const val SUPERUSER_PASSWORD = "superSenha@123"
        private const val LISTAR_EMAIL = "listar@test.com"
        private const val LISTAR_PASSWORD = "listarSenha@123"
        private const val LER_COMPLETO_EMAIL = "lercompleto@test.com"
        private const val LER_COMPLETO_PASSWORD = "lerCompletoSenha@123"
        private const val ALVO_EMAIL = "alvo@test.com"
        private const val ALVO_PASSWORD = "alvoSenha@123"

        // email também é sensível desde o commit que aplicou @SensitiveField em email:
        // requer USUARIO:LER_COMPLETO, USUARIO:EDITAR ou ser o dono.
        private val CAMPOS_SENSIVEIS =
            listOf("email", "id_de_molay", "data_nascimento", "data_iniciacao", "data_elevacao")
    }

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var listarHeaders: HttpHeaders
    private lateinit var lerCompletoHeaders: HttpHeaders
    private lateinit var alvoHeaders: HttpHeaders

    private lateinit var alvoUsername: String

    @BeforeEach
    fun setup() {
        // Superuser criado mas sem login aqui: o login é feito inline em SuperuserBypass
        // para não exceder login-capacity=4 do rate limiter de integração.
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(SUPERUSER_EMAIL)
            it.password.set(SUPERUSER_PASSWORD)
        }

        val permListar = permissionFactory.create { it.nome.set(Permissao.USUARIO_LISTAR.codigo) }
        val roleListar = roleFactory.create { it.permissions.set(setOf(permListar)) }
        val listarUsuario =
            usuarioFactory.create {
                it.email.set(LISTAR_EMAIL)
                it.password.set(LISTAR_PASSWORD)
            }
        usuarioFactory.grantRole(listarUsuario.id, roleListar.id)
        listarHeaders = loginAs(LISTAR_EMAIL, LISTAR_PASSWORD)

        val permLerCompleto = permissionFactory.create { it.nome.set(Permissao.USUARIO_LER_COMPLETO.codigo) }
        val roleLerCompleto = roleFactory.create { it.permissions.set(setOf(permListar, permLerCompleto)) }
        val lerCompletoUsuario =
            usuarioFactory.create {
                it.email.set(LER_COMPLETO_EMAIL)
                it.password.set(LER_COMPLETO_PASSWORD)
            }
        usuarioFactory.grantRole(lerCompletoUsuario.id, roleLerCompleto.id)
        lerCompletoHeaders = loginAs(LER_COMPLETO_EMAIL, LER_COMPLETO_PASSWORD)

        val alvo =
            usuarioFactory.create {
                it.email.set(ALVO_EMAIL)
                it.password.set(ALVO_PASSWORD)
            }
        alvoUsername = alvo.username

        usuarioFactory.grantRole(alvo.id, roleListar.id)
        alvoHeaders = loginAs(ALVO_EMAIL, ALVO_PASSWORD)
    }

    private fun getUsuarioMap(
        username: String,
        headers: HttpHeaders,
    ): Map<*, *> {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$username",
                HttpMethod.GET,
                HttpEntity<Void>(headers),
                String::class.java,
            )
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        @Suppress("UNCHECKED_CAST")
        return objectMapper.readValue(response.body!!, Map::class.java)
    }

    @Nested
    @DisplayName("USUARIO:LISTAR sem USUARIO:LER_COMPLETO — alvo outro usuário")
    inner class ListarSemLerCompleto {
        @Test
        @DisplayName("200: Campos sensíveis ausentes do JSON")
        fun `campos sensiveis ausentes`() {
            val body = getUsuarioMap(alvoUsername, listarHeaders)

            CAMPOS_SENSIVEIS.forEach { campo ->
                assertThat(body.containsKey(campo))
                    .`as`("campo '$campo' deveria estar ausente para caller sem LER_COMPLETO")
                    .isFalse()
            }
        }

        @Test
        @DisplayName("200: Campos básicos presentes e owner_id ausente")
        fun `campos basicos presentes e owner_id ausente`() {
            val body = getUsuarioMap(alvoUsername, listarHeaders)

            assertThat(body.containsKey("id")).isTrue()
            assertThat(body.containsKey("username")).isTrue()
            // email é @SensitiveField — ausente para caller sem LER_COMPLETO/EDITAR vendo outro usuário
            assertThat(body.containsKey("email")).isFalse()
            assertThat(body.containsKey("ativo")).isTrue()
            // owner_id é campo interno de OwnedResource e nunca deve ser exposto
            assertThat(body.containsKey("owner_id")).isFalse()
        }
    }

    @Nested
    @DisplayName("USUARIO:LISTAR sem USUARIO:LER_COMPLETO — alvo si mesmo")
    inner class ListarSiMesmo {
        @Test
        @DisplayName("200: Campos sensíveis presentes via allowOwner")
        fun `campos sensiveis presentes para o dono do recurso`() {
            val body = getUsuarioMap(alvoUsername, alvoHeaders)

            CAMPOS_SENSIVEIS.forEach { campo ->
                assertThat(body.containsKey(campo))
                    .`as`("campo '$campo' deveria estar presente para o dono do recurso")
                    .isTrue()
            }
        }
    }

    @Nested
    @DisplayName("USUARIO:LISTAR + USUARIO:LER_COMPLETO — alvo outro usuário")
    inner class LerCompletoOutro {
        @Test
        @DisplayName("200: Campos sensíveis presentes")
        fun `campos sensiveis presentes com LER_COMPLETO`() {
            val body = getUsuarioMap(alvoUsername, lerCompletoHeaders)

            CAMPOS_SENSIVEIS.forEach { campo ->
                assertThat(body.containsKey(campo))
                    .`as`("campo '$campo' deveria estar presente com USUARIO:LER_COMPLETO")
                    .isTrue()
            }
        }
    }

    @Nested
    @DisplayName("Superuser — qualquer alvo")
    inner class SuperuserBypass {
        @Test
        @DisplayName("200: Superuser vê todos os campos")
        fun `superuser ve todos os campos`() {
            // Login inline: @BeforeEach usa 3 tokens (listar+lerCompleto+alvo); resta 1 para cá.
            val headers = loginAs(SUPERUSER_EMAIL, SUPERUSER_PASSWORD)
            val body = getUsuarioMap(alvoUsername, headers)

            CAMPOS_SENSIVEIS.forEach { campo ->
                assertThat(body.containsKey(campo))
                    .`as`("campo '$campo' deveria estar presente para superuser")
                    .isTrue()
            }
        }
    }

    @Nested
    @DisplayName("Sem sessão ou sem USUARIO:LISTAR")
    inner class SemPermissao {
        @Test
        @DisplayName("401: Sem sessão retorna Unauthorized")
        fun `sem sessao retorna Unauthorized`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/$alvoUsername",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Sem USUARIO:LISTAR e sem ser dono retorna Forbidden")
        fun `sem listar e sem ser dono retorna Forbidden`() {
            val semPermEmail = "semperm.selfview@test.com"
            val semPermPassword = "semPermSenha123"
            usuarioFactory.create {
                it.email.set(semPermEmail)
                it.password.set(semPermPassword)
            }
            val semPermHeaders = loginAs(semPermEmail, semPermPassword)

            val response =
                restTemplate.exchange(
                    "$BASE_URL/$alvoUsername",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }

        @Test
        @DisplayName("200: Sem USUARIO:LISTAR mas sendo o dono retorna Ok com campos sensíveis")
        fun `sem listar sendo o dono retorna Ok`() {
            val selfEmail = "self.selfview@test.com"
            val selfPassword = "selfSenha123"
            val selfUsuario =
                usuarioFactory.create {
                    it.email.set(selfEmail)
                    it.password.set(selfPassword)
                }
            val selfHeaders = loginAs(selfEmail, selfPassword)

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${selfUsuario.username}",
                    HttpMethod.GET,
                    HttpEntity<Void>(selfHeaders),
                    String::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            val body = objectMapper.readValue(response.body!!, Map::class.java)
            assertThat(body.containsKey("id")).isTrue()
            assertThat(body.containsKey("username")).isTrue()
        }
    }
}
