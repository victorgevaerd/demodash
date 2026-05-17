package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.domain.model.Permissao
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

        private val CAMPOS_SENSIVEIS = listOf("id_de_molay", "data_nascimento", "data_iniciacao", "data_elevacao")
    }

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var superuserHeaders: HttpHeaders
    private lateinit var listarHeaders: HttpHeaders
    private lateinit var lerCompletoHeaders: HttpHeaders
    private lateinit var alvoHeaders: HttpHeaders

    private lateinit var alvoUsername: String

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(SUPERUSER_EMAIL)
            it.password.set(SUPERUSER_PASSWORD)
        }
        superuserHeaders = loginAs(SUPERUSER_EMAIL, SUPERUSER_PASSWORD)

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
        @DisplayName("200: Campos básicos presentes")
        fun `campos basicos presentes`() {
            val body = getUsuarioMap(alvoUsername, listarHeaders)

            assertThat(body.containsKey("id")).isTrue()
            assertThat(body.containsKey("username")).isTrue()
            assertThat(body.containsKey("email")).isTrue()
            assertThat(body.containsKey("ativo")).isTrue()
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
            val body = getUsuarioMap(alvoUsername, superuserHeaders)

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
    }
}
