package com.demodash.backend.modules.role.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import com.demodash.backend.modules.role.infrastructure.persistence.entity.RoleEntity
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import com.demodash.backend.modules.role.infrastructure.persistence.repository.RoleJpaRepository
import com.demodash.backend.modules.role.infrastructure.web.dto.RoleResponse
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Instant
import java.util.UUID

class RoleControllerIT : BaseIntegrationTest() {
    @Autowired private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    @Autowired private lateinit var permissionJpaRepository: PermissionJpaRepository

    @Autowired private lateinit var roleJpaRepository: RoleJpaRepository

    @Autowired private lateinit var jdbcTemplate: JdbcTemplate

    companion object {
        private const val ROLES_URL = "/v1/roles"
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "senha123"
        private const val USER_EMAIL = "user@test.com"
        private const val USER_PASSWORD = "senha123"

        private val NOW = Instant.parse("2025-06-01T12:00:00Z")
    }

    private lateinit var permissaoId: UUID
    private lateinit var adminHeaders: HttpHeaders

    @BeforeEach
    fun setup() {
        permissaoId =
            permissionJpaRepository
                .save(
                    PermissionEntity(id = UUID.randomUUID(), nome = "USUARIO:LISTAR", sistema = false),
                ).id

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

        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)
    }

    private fun criarRoleRequest(
        nome: String = "Perfil Teste",
        descricao: String? = null,
        permissionIds: Set<UUID> = setOf(permissaoId),
    ) = mapOf("nome" to nome, "descricao" to descricao, "permission_ids" to permissionIds)

    private fun criarRoleSistema(nome: String = "SISTEMA"): RoleEntity =
        roleJpaRepository.save(
            RoleEntity(
                id = UUID.randomUUID(),
                nome = nome,
                descricao = null,
                sistema = true,
                permissions = mutableSetOf(),
                createdAt = NOW,
                updatedAt = NOW,
            ),
        )

    @Nested
    @DisplayName("POST $ROLES_URL")
    inner class CriarRole {
        @Test
        @DisplayName("201: Superuser deve criar role com sucesso")
        fun `superuser deve criar role com sucesso`() {
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest("Secretário"), adminHeaders),
                    RoleResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.nome).isEqualTo("Secretário")
            assertThat(response.body!!.sistema).isFalse()
            assertThat(response.body!!.permissions).hasSize(1)
            assertThat(response.body!!.id).isNotNull()
        }

        @Test
        @DisplayName("400: Deve retornar erro de validação para nome muito curto")
        fun `deve retornar 400 para nome muito curto`() {
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest(nome = "AB"), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDATION_ERROR")
        }

        @Test
        @DisplayName("400: Deve retornar erro de validação para lista de permissões vazia")
        fun `deve retornar 400 para lista de permissoes vazia`() {
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest(permissionIds = emptySet()), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDATION_ERROR")
        }

        @Test
        @DisplayName("409: Deve retornar conflito ao criar role com nome duplicado")
        fun `deve retornar 409 para nome duplicado`() {
            restTemplate.exchange(
                ROLES_URL,
                HttpMethod.POST,
                HttpEntity(criarRoleRequest("Duplicado"), adminHeaders),
                RoleResponse::class.java,
            )

            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest("Duplicado"), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("ROLE_NOME_DUPLICADO")
        }

        @Test
        @DisplayName("409: Verificação de duplicidade deve ser case-insensitive")
        fun `verificacao de duplicidade deve ser case insensitive`() {
            restTemplate.exchange(
                ROLES_URL,
                HttpMethod.POST,
                HttpEntity(criarRoleRequest("Secretário"), adminHeaders),
                RoleResponse::class.java,
            )

            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest("SECRETÁRIO"), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest()),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Usuário sem permissão ROLE:CRIAR deve receber Forbidden")
        fun `usuario sem permissao deve receber 403`() {
            val userHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRoleRequest(), userHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET $ROLES_URL")
    inner class ListarRoles {
        @Test
        @DisplayName("200: Superuser deve listar roles paginadas")
        fun `superuser deve listar roles paginadas`() {
            restTemplate.exchange(
                ROLES_URL,
                HttpMethod.POST,
                HttpEntity(criarRoleRequest("Alpha"), adminHeaders),
                RoleResponse::class.java,
            )
            restTemplate.exchange(
                ROLES_URL,
                HttpMethod.POST,
                HttpEntity(criarRoleRequest("Beta"), adminHeaders),
                RoleResponse::class.java,
            )

            val typeRef = object : ParameterizedTypeReference<Map<String, Any>>() {}
            val response = restTemplate.exchange(ROLES_URL, HttpMethod.GET, HttpEntity<Void>(adminHeaders), typeRef)

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            @Suppress("UNCHECKED_CAST")
            assertThat(response.body!!["content"] as List<*>).hasSizeGreaterThanOrEqualTo(2)
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Usuário sem permissão deve receber Forbidden")
        fun `usuario sem permissao deve receber 403`() {
            val userHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    ROLES_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(userHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET $ROLES_URL/{id}")
    inner class BuscarRole {
        @Test
        @DisplayName("200: Deve retornar role pelo id")
        fun `deve retornar role pelo id`() {
            val criado =
                restTemplate
                    .exchange(
                        ROLES_URL,
                        HttpMethod.POST,
                        HttpEntity(criarRoleRequest("Consultor"), adminHeaders),
                        RoleResponse::class.java,
                    ).body!!

            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${criado.id}",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    RoleResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.nome).isEqualTo("Consultor")
        }

        @Test
        @DisplayName("404: Deve retornar Not Found para id inexistente")
        fun `deve retornar 404 para id inexistente`() {
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${UUID.randomUUID()}",
                    HttpMethod.GET,
                    HttpEntity<Void>(adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${UUID.randomUUID()}",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }
    }

    @Nested
    @DisplayName("PUT $ROLES_URL/{id}")
    inner class EditarRole {
        @Test
        @DisplayName("200: Deve editar role com sucesso")
        fun `deve editar role com sucesso`() {
            val criado =
                restTemplate
                    .exchange(
                        ROLES_URL,
                        HttpMethod.POST,
                        HttpEntity(criarRoleRequest("Original"), adminHeaders),
                        RoleResponse::class.java,
                    ).body!!

            val editRequest =
                mapOf(
                    "nome" to "Editado",
                    "descricao" to "Nova desc",
                    "permission_ids" to setOf(permissaoId),
                )
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${criado.id}",
                    HttpMethod.PUT,
                    HttpEntity(editRequest, adminHeaders),
                    RoleResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.nome).isEqualTo("Editado")
            assertThat(response.body!!.descricao).isEqualTo("Nova desc")
        }

        @Test
        @DisplayName("409: Deve retornar conflito ao editar para nome já existente")
        fun `deve retornar 409 ao editar para nome ja existente`() {
            restTemplate.exchange(
                ROLES_URL,
                HttpMethod.POST,
                HttpEntity(criarRoleRequest("Alpha"), adminHeaders),
                RoleResponse::class.java,
            )
            val beta =
                restTemplate
                    .exchange(
                        ROLES_URL,
                        HttpMethod.POST,
                        HttpEntity(criarRoleRequest("Beta"), adminHeaders),
                        RoleResponse::class.java,
                    ).body!!

            val editRequest = mapOf("nome" to "Alpha", "descricao" to null, "permission_ids" to setOf(permissaoId))
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${beta.id}",
                    HttpMethod.PUT,
                    HttpEntity(editRequest, adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("ROLE_NOME_DUPLICADO")
        }

        @Test
        @DisplayName("403: Deve retornar Forbidden ao editar role de sistema")
        fun `deve retornar 403 ao editar role de sistema`() {
            val roleSistema = criarRoleSistema("ROOT")
            val editRequest = mapOf("nome" to "ROOT2", "descricao" to null, "permission_ids" to setOf(permissaoId))
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${roleSistema.id}",
                    HttpMethod.PUT,
                    HttpEntity(editRequest, adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ROLE_SISTEMA_IMUTAVEL")
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val editRequest = mapOf("nome" to "Teste", "descricao" to null, "permission_ids" to setOf(permissaoId))
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${UUID.randomUUID()}",
                    HttpMethod.PUT,
                    HttpEntity(editRequest),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }
    }

    @Nested
    @DisplayName("DELETE $ROLES_URL/{id}")
    inner class DeletarRole {
        @Test
        @DisplayName("204: Deve deletar role com sucesso")
        fun `deve deletar role com sucesso`() {
            val criado =
                restTemplate
                    .exchange(
                        ROLES_URL,
                        HttpMethod.POST,
                        HttpEntity(criarRoleRequest("ParaDeletar"), adminHeaders),
                        RoleResponse::class.java,
                    ).body!!

            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${criado.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(adminHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
            assertThat(roleJpaRepository.findById(criado.id)).isEmpty()
        }

        @Test
        @DisplayName("404: Deve retornar Not Found para id inexistente")
        fun `deve retornar 404 para id inexistente`() {
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${UUID.randomUUID()}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        }

        @Test
        @DisplayName("403: Deve retornar Forbidden ao deletar role de sistema")
        fun `deve retornar 403 ao deletar role de sistema`() {
            val roleSistema = criarRoleSistema("SISTEMA_ROLE")
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${roleSistema.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ROLE_SISTEMA_IMUTAVEL")
        }

        @Test
        @DisplayName("409: Deve retornar Conflict quando role está em uso por usuários")
        fun `deve retornar 409 quando role esta em uso por usuarios`() {
            val criado =
                restTemplate
                    .exchange(
                        ROLES_URL,
                        HttpMethod.POST,
                        HttpEntity(criarRoleRequest("EmUso"), adminHeaders),
                        RoleResponse::class.java,
                    ).body!!

            // Atribui o role ao usuário comum via JDBC direto para simular uso
            val userEntity = usuarioJpaRepository.findByEmailIgnoreCase(USER_EMAIL)!!
            jdbcTemplate.update(
                "INSERT INTO demodash.TB_USUARIO_ROLES (USUARIO_ID, ROLE_ID) VALUES (?, ?)",
                userEntity.id,
                criado.id,
            )

            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${criado.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_CONFLICT")
        }

        @Test
        @DisplayName("401: Deve retornar Unauthorized sem sessão")
        fun `deve retornar 401 sem sessao`() {
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${UUID.randomUUID()}",
                    HttpMethod.DELETE,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }

        @Test
        @DisplayName("403: Usuário sem permissão deve receber Forbidden")
        fun `usuario sem permissao deve receber 403`() {
            val criado =
                restTemplate
                    .exchange(
                        ROLES_URL,
                        HttpMethod.POST,
                        HttpEntity(criarRoleRequest("ParaDeletar2"), adminHeaders),
                        RoleResponse::class.java,
                    ).body!!

            val userHeaders = loginAs(USER_EMAIL, USER_PASSWORD)
            val response =
                restTemplate.exchange(
                    "$ROLES_URL/${criado.id}",
                    HttpMethod.DELETE,
                    HttpEntity<Void>(userHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }
}
