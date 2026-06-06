package com.demodash.backend.modules.role.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.infrastructure.web.dto.AtualizarUsuariosDoRoleRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResumoResponse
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

@DisplayName("GET/PUT /v1/roles/{id}/usuarios")
class GerenciarUsuariosDoRoleControllerIT : BaseIntegrationTest() {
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
    private lateinit var targetRoleId: UUID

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

        targetRoleId = roleFactory.create().id
    }

    @Nested
    @DisplayName("GET /v1/roles/{id}/usuarios")
    inner class ListarUsuarios {
        @Test
        @DisplayName("401: Rejeita sem autenticação")
        fun `rejeita sem autenticacao`() {
            val response =
                restTemplate.getForEntity(
                    "/v1/roles/$targetRoleId/usuarios",
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Rejeita usuário sem USUARIO:LISTAR")
        fun `rejeita sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/roles/$targetRoleId/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("200: Retorna lista vazia quando perfil não tem usuários ativos")
        fun `retorna lista vazia sem usuarios`() {
            val response =
                restTemplate.exchange(
                    "/v1/roles/$targetRoleId/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<UsuarioResumoResponse>>() {},
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).isEmpty()
        }

        @Test
        @DisplayName("200: Retorna apenas usuários com atribuição ativa (DATA_FIM IS NULL)")
        fun `retorna somente usuarios ativos`() {
            val ativo = usuarioFactory.create()
            usuarioFactory.grantRole(ativo.id, targetRoleId)

            val expirado = usuarioFactory.create()
            usuarioFactory.grantRole(expirado.id, targetRoleId)
            usuarioFactory.revokeRole(expirado.id, targetRoleId)

            val response =
                restTemplate.exchange(
                    "/v1/roles/$targetRoleId/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<UsuarioResumoResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.map { it.id }).containsExactly(ativo.id)
        }

        @Test
        @DisplayName("404: Retorna NOT_FOUND para role inexistente")
        fun `retorna not found para role inexistente`() {
            val response =
                restTemplate.exchange(
                    "/v1/roles/${UUID.randomUUID()}/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }
    }

    @Nested
    @DisplayName("PUT /v1/roles/{id}/usuarios")
    inner class AtualizarUsuarios {
        @Test
        @DisplayName("401: Rejeita sem autenticação")
        fun `rejeita sem autenticacao`() {
            val response =
                restTemplate.exchange(
                    "/v1/roles/$targetRoleId/usuarios",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarUsuariosDoRoleRequest(emptySet())),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("204: Atribuição bem-sucedida não afeta outros perfis dos usuários")
        fun `atribui usuarios sem afetar outros perfis`() {
            val outroRole = roleFactory.create()
            val usuario = usuarioFactory.create()
            usuarioFactory.grantRole(usuario.id, outroRole.id)

            val response =
                restTemplate.exchange(
                    "/v1/roles/$targetRoleId/usuarios",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarUsuariosDoRoleRequest(setOf(usuario.id)), adminHeaders),
                    Void::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            val usuariosDoTarget =
                restTemplate.exchange(
                    "/v1/roles/$targetRoleId/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<UsuarioResumoResponse>>() {},
                )
            assertThat(usuariosDoTarget.body!!.map { it.id }).containsExactly(usuario.id)

            val usuariosDoOutro =
                restTemplate.exchange(
                    "/v1/roles/${outroRole.id}/usuarios",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    object : ParameterizedTypeReference<List<UsuarioResumoResponse>>() {},
                )
            assertThat(usuariosDoOutro.body!!.map { it.id }).containsExactly(usuario.id)
        }

        @Test
        @DisplayName("403: Não-superuser não pode atribuir role com permission-sistema")
        fun `nao superuser nao pode atribuir role com permissao sistema`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }
            val usuario = usuarioFactory.create()

            val response =
                restTemplate.exchange(
                    "/v1/roles/${roleComPermSistema.id}/usuarios",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarUsuariosDoRoleRequest(setOf(usuario.id)), atribuidorHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("PERMISSAO_SISTEMA_REQUER_ADMIN")
        }

        @Test
        @DisplayName("204: Superuser pode atribuir role com permission-sistema")
        fun `superuser pode atribuir role com permissao sistema`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }
            val usuario = usuarioFactory.create()

            val response =
                restTemplate.exchange(
                    "/v1/roles/${roleComPermSistema.id}/usuarios",
                    HttpMethod.PUT,
                    HttpEntity(AtualizarUsuariosDoRoleRequest(setOf(usuario.id)), adminHeaders),
                    Void::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }
    }
}
