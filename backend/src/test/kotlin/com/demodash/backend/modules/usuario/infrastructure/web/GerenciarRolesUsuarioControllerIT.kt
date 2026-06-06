package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.infrastructure.web.dto.RoleResumoResponse
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarRolesRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.util.UUID

@DisplayName("GET/PUT /v1/usuarios/{username}/roles")
class GerenciarRolesUsuarioControllerIT : BaseIntegrationTest() {
    companion object {
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "adminSenha123"
        private const val EDITOR_EMAIL = "editor@test.com"
        private const val EDITOR_PASSWORD = "editorSenha123"
        private const val ATRIBUIDOR_EMAIL = "atribuidor@test.com"
        private const val ATRIBUIDOR_PASSWORD = "atribuidorSenha123"
        private const val SEM_PERM_EMAIL = "semperm@test.com"
        private const val SEM_PERM_PASSWORD = "semPermSenha123"
    }

    private lateinit var adminHeaders: HttpHeaders
    private lateinit var editorHeaders: HttpHeaders
    private lateinit var atribuidorHeaders: HttpHeaders
    private lateinit var semPermHeaders: HttpHeaders
    private lateinit var targetUsername: String
    private lateinit var roleId1: UUID
    private lateinit var roleId2: UUID

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(ADMIN_EMAIL)
            it.password.set(ADMIN_PASSWORD)
        }
        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)

        val permListar = permissionFactory.create { it.nome.set(Permissao.USUARIO_LISTAR.codigo) }
        val permEditar = permissionFactory.create { it.nome.set(Permissao.USUARIO_EDITAR.codigo) }
        val roleEditor = roleFactory.create { it.permissions.set(setOf(permListar, permEditar)) }
        val editorUsuario =
            usuarioFactory.create {
                it.email.set(EDITOR_EMAIL)
                it.password.set(EDITOR_PASSWORD)
            }
        usuarioFactory.grantRole(editorUsuario.id, roleEditor.id)
        editorHeaders = loginAs(EDITOR_EMAIL, EDITOR_PASSWORD)

        // Caller com USUARIO:LISTAR + USUARIO:ATRIBUIR_ROLE (mas não superuser)
        val permAtribuir = permissionFactory.create { it.nome.set(Permissao.USUARIO_ATRIBUIR_ROLE.codigo) }
        val roleAtribuidor = roleFactory.create { it.permissions.set(setOf(permListar, permAtribuir)) }
        val atribuidorUsuario =
            usuarioFactory.create {
                it.email.set(ATRIBUIDOR_EMAIL)
                it.password.set(ATRIBUIDOR_PASSWORD)
            }
        usuarioFactory.grantRole(atribuidorUsuario.id, roleAtribuidor.id)
        atribuidorHeaders = loginAs(ATRIBUIDOR_EMAIL, ATRIBUIDOR_PASSWORD)

        usuarioFactory.create {
            it.email.set(SEM_PERM_EMAIL)
            it.password.set(SEM_PERM_PASSWORD)
        }
        semPermHeaders = loginAs(SEM_PERM_EMAIL, SEM_PERM_PASSWORD)

        val target = usuarioFactory.create()
        targetUsername = target.username
        roleId1 = roleFactory.create { it.nome.set("Role A") }.id
        roleId2 = roleFactory.create { it.nome.set("Role B") }.id
    }

    @Nested
    @DisplayName("GET /v1/usuarios/{username}/roles")
    inner class ListarRoles {
        @Test
        @DisplayName("401: Rejeita sem autenticação")
        fun `rejeita sem autenticacao`() {
            val response =
                restTemplate.getForEntity(
                    "/v1/usuarios/$targetUsername/roles",
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Rejeita usuário sem USUARIO:LISTAR e não-self")
        fun `rejeita sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("200: Retorna lista vazia quando usuário não tem perfis")
        fun `retorna lista vazia sem perfis`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<RoleResumoResponse>>() {},
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).isEmpty()
        }

        @Test
        @DisplayName("200: Retorna apenas perfis com atribuição ativa")
        fun `retorna somente perfis ativos`() {
            val target = usuarioFactory.create()
            usuarioFactory.grantRole(target.id, roleId1)

            val response =
                restTemplate.exchange(
                    "/v1/usuarios/${target.username}/roles",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<RoleResumoResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.map { it.id }).containsExactly(roleId1)
        }
    }

    @Nested
    @DisplayName("PUT /v1/usuarios/{username}/roles")
    inner class AtualizarRoles {
        @Test
        @DisplayName("401: Rejeita sem autenticação")
        fun `rejeita sem autenticacao`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(emptySet())),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Rejeita usuário sem USUARIO:ATRIBUIR_ROLE")
        fun `rejeita sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(emptySet()), semPermHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("204: Atribuição bem-sucedida retorna sem corpo")
        fun `atribui roles com sucesso`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(setOf(roleId1)), adminHeaders),
                    Void::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            val getRoles =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<RoleResumoResponse>>() {},
                )
            assertThat(getRoles.body!!.map { it.id }).containsExactly(roleId1)
        }

        @Test
        @DisplayName("403: Não-superuser não pode atribuir role com permission-sistema")
        fun `nao superuser nao pode atribuir role com permissao sistema`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }

            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(setOf(roleComPermSistema.id)), atribuidorHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("PERMISSAO_SISTEMA_REQUER_ADMIN")
        }

        @Test
        @DisplayName("404: Retorna NOT_FOUND para roleId inexistente")
        fun `retorna not found para role inexistente`() {
            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(setOf(UUID.randomUUID())), adminHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("204: Superuser pode atribuir role com permission-sistema")
        fun `superuser pode atribuir role com permissao sistema`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }

            val response =
                restTemplate.exchange(
                    "/v1/usuarios/$targetUsername/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(setOf(roleComPermSistema.id)), adminHeaders),
                    Void::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("403: Não-superuser com USUARIO:ATRIBUIR_ROLE não pode atualizar roles de superusuário")
        fun `nao-superuser nao pode atualizar roles de superusuario`() {
            val superusuarioAlvo =
                usuarioFactory.create {
                    it.superuser.set(true)
                }

            val response =
                restTemplate.exchange(
                    "/v1/usuarios/${superusuarioAlvo.username}/roles",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarRolesRequest(setOf(roleId1)), atribuidorHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }
    }
}
