package com.demodash.backend.modules.role.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import com.demodash.backend.modules.role.infrastructure.persistence.entity.RoleEntity
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import com.demodash.backend.modules.role.infrastructure.persistence.repository.RoleJpaRepository
import com.demodash.backend.modules.role.infrastructure.web.dto.PermissionResponse
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Instant
import java.util.UUID

class PermissionControllerIT : BaseIntegrationTest() {
    @Autowired private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    @Autowired private lateinit var permissionJpaRepository: PermissionJpaRepository

    @Autowired private lateinit var roleJpaRepository: RoleJpaRepository

    @Autowired private lateinit var jdbcTemplate: JdbcTemplate

    companion object {
        private const val PERMISSIONS_URL = "/v1/permissions"
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "senha123"
        private const val USER_EMAIL = "user@test.com"
        private const val USER_PASSWORD = "senha123"
    }

    @BeforeEach
    fun setup() {
        permissionJpaRepository.save(
            PermissionEntity(id = UUID.randomUUID(), nome = "PERMISSION:LISTAR", sistema = false),
        )
        permissionJpaRepository.save(
            PermissionEntity(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false),
        )

        usuarioFactory.create {
            it.email.set(ADMIN_EMAIL)
            it.password.set(ADMIN_PASSWORD)
        }
        val adminEntity = usuarioJpaRepository.findByEmailIgnoreCase(ADMIN_EMAIL)!!
        usuarioJpaRepository.save(adminEntity.copy(superuser = true))

        usuarioFactory.create {
            it.email.set(USER_EMAIL)
            it.password.set(USER_PASSWORD)
        }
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
            assertThat(response.body!!.map { it.nome }).contains("PERMISSION:LISTAR", "USUARIO:LISTAR")
        }

        @Test
        @DisplayName("200: Usuário com PERMISSION:LISTAR (via role) deve acessar o endpoint")
        fun `usuario com PERMISSION LISTAR deve acessar o endpoint`() {
            val perm = permissionJpaRepository.findAll().first { it.nome == "PERMISSION:LISTAR" }
            val now = Instant.now()
            val role =
                roleJpaRepository.save(
                    RoleEntity(
                        id = UUID.randomUUID(),
                        nome = "Visualizador",
                        descricao = null,
                        sistema = false,
                        permissions = mutableSetOf(perm),
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            val userEntity = usuarioJpaRepository.findByEmailIgnoreCase(USER_EMAIL)!!
            jdbcTemplate.update(
                "INSERT INTO demodash.TB_USUARIO_ROLES (USUARIO_ID, ROLE_ID) VALUES (?, ?)",
                userEntity.id,
                role.id,
            )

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
