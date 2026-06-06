package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@DisplayName("PATCH /v1/usuarios/{username}/desativar e /reativar")
class DesativarUsuarioIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "adminSenha@123"
        private const val CALLER_EMAIL = "caller@test.com"
        private const val CALLER_PASSWORD = "callerSenha@123"
        private const val ALVO_EMAIL = "alvo@test.com"
        private const val ALVO_PASSWORD = "alvoSenha@123"
        private const val SEM_PERM_EMAIL = "semperm@test.com"
        private const val SEM_PERM_PASSWORD = "semPermSenha@123"
    }

    private lateinit var adminHeaders: HttpHeaders
    private lateinit var callerHeaders: HttpHeaders
    private lateinit var semPermissaoHeaders: HttpHeaders

    private lateinit var adminUsername: String
    private lateinit var callerUsername: String

    @BeforeEach
    fun setup() {
        val adminUsuario =
            usuarioFactory.create {
                it.superuser.set(true)
                it.email.set(ADMIN_EMAIL)
                it.password.set(ADMIN_PASSWORD)
            }
        adminUsername = adminUsuario.username
        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)

        val permDesativar = permissionFactory.create { it.nome.set(Permissao.USUARIO_DESATIVAR.codigo) }
        val roleComPermissao = roleFactory.create { it.permissions.set(setOf(permDesativar)) }
        val callerUsuario =
            usuarioFactory.create {
                it.email.set(CALLER_EMAIL)
                it.password.set(CALLER_PASSWORD)
            }
        callerUsername = callerUsuario.username
        usuarioFactory.grantRole(callerUsuario.id, roleComPermissao.id)
        callerHeaders = loginAs(CALLER_EMAIL, CALLER_PASSWORD)

        usuarioFactory.create {
            it.email.set(SEM_PERM_EMAIL)
            it.password.set(SEM_PERM_PASSWORD)
        }
        semPermissaoHeaders = loginAs(SEM_PERM_EMAIL, SEM_PERM_PASSWORD)
    }

    @Nested
    @DisplayName("Desativar")
    inner class Desativar {
        @Test
        @DisplayName("204: Admin desativa usuário normal com sucesso")
        fun `admin desativa usuario normal com sucesso`() {
            val alvo =
                usuarioFactory.create {
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${alvo.username}/desativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(adminHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("204: Caller com USUARIO:DESATIVAR desativa com sucesso")
        fun `caller com USUARIO DESATIVAR desativa com sucesso`() {
            val alvo =
                usuarioFactory.create {
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${alvo.username}/desativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(callerHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("204: Desativar invalida as sessões ativas do alvo")
        fun `desativar invalida sessoes ativas do alvo`() {
            val alvo =
                usuarioFactory.create {
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                }
            val alvoHeaders = loginAs(ALVO_EMAIL, ALVO_PASSWORD)

            val meAntes =
                restTemplate.exchange(
                    "/v1/me",
                    HttpMethod.GET,
                    HttpEntity<Void>(alvoHeaders),
                    Void::class.java,
                )
            assertThat(meAntes.statusCode).isEqualTo(HttpStatus.OK)

            restTemplate.exchange(
                "$BASE_URL/${alvo.username}/desativar",
                HttpMethod.PATCH,
                HttpEntity<Void>(adminHeaders),
                Void::class.java,
            )

            val meDepois =
                restTemplate.exchange(
                    "/v1/me",
                    HttpMethod.GET,
                    HttpEntity<Void>(alvoHeaders),
                    ApiErrorResponse::class.java,
                )
            assertThat(meDepois.statusCode).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("409 OPERACAO_INVALIDA: Caller não pode desativar a própria conta")
        fun `admin nao pode desativar a propria conta`() {
            // callerHeaders possui USUARIO:DESATIVAR — tenta desativar si mesmo
            val response =
                restTemplate.exchange(
                    "$BASE_URL/$callerUsername/desativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(callerHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("OPERACAO_INVALIDA")
        }

        @Test
        @DisplayName("403: Caller não-superuser com USUARIO:DESATIVAR não pode desativar superusuário")
        fun `nao-superuser nao pode desativar superusuario`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/$adminUsername/desativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(callerHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }

        @Test
        @DisplayName("204: Superuser pode desativar outro superusuário quando não é o único")
        fun `superuser pode desativar outro superusuario quando nao e o unico`() {
            val outroSuperuser =
                usuarioFactory.create {
                    it.superuser.set(true)
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${outroSuperuser.username}/desativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(adminHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        }

        @Test
        @DisplayName("403: Sem USUARIO:DESATIVAR retorna Forbidden")
        fun `sem USUARIO DESATIVAR retorna Forbidden`() {
            val alvo =
                usuarioFactory.create {
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${alvo.username}/desativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(semPermissaoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }

        @Test
        @DisplayName("401: Sem sessão retorna Unauthorized")
        fun `sem sessao retorna Unauthorized`() {
            val response =
                restTemplate.exchange(
                    "$BASE_URL/qualquer/desativar",
                    HttpMethod.PATCH,
                    HttpEntity.EMPTY,
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }
    }

    @Nested
    @DisplayName("Reativar")
    inner class Reativar {
        @Test
        @DisplayName("204: Admin reativa usuário inativo com sucesso")
        fun `admin reativa usuario inativo com sucesso`() {
            val alvo =
                usuarioFactory.create {
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                    it.bloqueado.set(true)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${alvo.username}/reativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(adminHeaders),
                    Void::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

            val loginDepois =
                restTemplate.postForEntity(
                    "/v1/auth/login",
                    mapOf("email" to ALVO_EMAIL, "password" to ALVO_PASSWORD),
                    Void::class.java,
                )
            assertThat(loginDepois.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("403: Sem USUARIO:DESATIVAR retorna Forbidden ao reativar")
        fun `sem USUARIO DESATIVAR retorna Forbidden ao reativar`() {
            val alvo =
                usuarioFactory.create {
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                    it.bloqueado.set(true)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${alvo.username}/reativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(semPermissaoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("403: Caller não-superuser com USUARIO:DESATIVAR não pode reativar superusuário")
        fun `nao-superuser nao pode reativar superusuario`() {
            val superusuarioInativo =
                usuarioFactory.create {
                    it.superuser.set(true)
                    it.email.set(ALVO_EMAIL)
                    it.password.set(ALVO_PASSWORD)
                    it.bloqueado.set(true)
                }

            val response =
                restTemplate.exchange(
                    "$BASE_URL/${superusuarioInativo.username}/reativar",
                    HttpMethod.PATCH,
                    HttpEntity<Void>(callerHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }
    }
}
