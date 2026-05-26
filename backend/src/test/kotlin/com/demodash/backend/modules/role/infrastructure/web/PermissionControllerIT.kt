package com.demodash.backend.modules.role.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.domain.model.Permissao
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.infrastructure.web.dto.PermissionResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.util.UUID

class PermissionControllerIT : BaseIntegrationTest() {
    companion object {
        private const val PERMISSIONS_URL = "/v1/permissions"
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "senha123"
        private const val USER_EMAIL = "user@test.com"
        private const val USER_PASSWORD = "senha123"
    }

    private lateinit var permListar: Permission
    private lateinit var userId: UUID

    @BeforeEach
    fun setup() {
        permListar = permissionFactory.create { it.nome.set(Permissao.PERMISSION_LISTAR.codigo) }
        permissionFactory.create { it.nome.set(Permissao.USUARIO_LISTAR.codigo) }

        usuarioFactory.create {
            it.email.set(ADMIN_EMAIL)
            it.password.set(ADMIN_PASSWORD)
            it.superuser.set(true)
        }
        val user =
            usuarioFactory.create {
                it.email.set(USER_EMAIL)
                it.password.set(USER_PASSWORD)
            }
        userId = user.id
    }

    @Nested
    @DisplayName("GET $PERMISSIONS_URL")
    inner class ListarPermissions {
        @Test
        @DisplayName("200: Superuser deve listar todas as permissões")
        fun `superuser deve listar todas as permissoes`() {
            val authHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)
            val response =
                restTemplate.exchange(
                    PERMISSIONS_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    Array<PermissionResponse>::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.map { it.nome })
                .contains(Permissao.PERMISSION_LISTAR.codigo, Permissao.USUARIO_LISTAR.codigo)
        }

        @Test
        @DisplayName("200: Usuário com PERMISSION:LISTAR (via role) deve acessar o endpoint")
        fun `usuario com PERMISSION LISTAR deve acessar o endpoint`() {
            val role =
                roleFactory.create {
                    it.nome.set("Visualizador")
                    it.permissions.set(setOf(permListar))
                }
            usuarioFactory.grantRole(userId, role.id)

            val authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    PERMISSIONS_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    Array<PermissionResponse>::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val response =
                restTemplate.exchange(
                    PERMISSIONS_URL,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Usuário sem permissão deve receber Forbidden")
        fun `usuario sem permissao deve receber 403`() {
            val authHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    PERMISSIONS_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(authHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }
}
