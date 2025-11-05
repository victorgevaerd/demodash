package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.RequestEntity

class UsuarioControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    companion object {
        private const val BASE_URL = "/v1/users"
    }

    @Nested
    @DisplayName("Usuário Anônimo")
    inner class UsuarioAnonimo {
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
                    assertThat(body.password).isEqualTo("plainPassword123")
                    assertThat(body.createdAt).isNotNull()
                    assertThat(body.updatedAt).isEqualTo(body.createdAt)
                })

                val usuariosNoDb = usuarioJpaRepository.findAll()
                assertThat(usuariosNoDb).hasSize(1)
                assertThat(usuariosNoDb[0].username).isEqualTo("testUser")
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

                val usuariosNoDb = usuarioJpaRepository.findAll()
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

                val usuariosNoDb = usuarioJpaRepository.findAll()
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
}
