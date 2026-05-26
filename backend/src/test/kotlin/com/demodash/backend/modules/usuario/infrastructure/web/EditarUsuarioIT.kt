package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.time.LocalDate

@DisplayName("PATCH /v1/usuarios/{username} — SpEL @usuarioAcessoExpressao.isSelf")
class EditarUsuarioIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private const val CALLER_COM_PERM_EMAIL = "caller.com.perm@test.com"
        private const val CALLER_COM_PERM_PASSWORD = "callerComPermSenha123"
        private const val CALLER_SEM_PERM_EMAIL = "caller.sem.perm@test.com"
        private const val CALLER_SEM_PERM_PASSWORD = "callerSemPermSenha123"
        private const val ALVO_EMAIL = "alvo.edicao@test.com"
        private const val ALVO_PASSWORD = "alvoSenha123"
    }

    private lateinit var callerComPermHeaders: HttpHeaders
    private lateinit var callerSemPermHeaders: HttpHeaders
    private lateinit var alvoUsername: String
    private lateinit var callerSemPermUsername: String

    @BeforeEach
    fun setup() {
        val permEditar = permissionFactory.create { it.nome.set(Permissao.USUARIO_EDITAR.codigo) }
        val roleComEditar = roleFactory.create { it.permissions.set(setOf(permEditar)) }

        val callerComPerm =
            usuarioFactory.create {
                it.email.set(CALLER_COM_PERM_EMAIL)
                it.password.set(CALLER_COM_PERM_PASSWORD)
            }
        usuarioFactory.grantRole(callerComPerm.id, roleComEditar.id)
        callerComPermHeaders = loginAs(CALLER_COM_PERM_EMAIL, CALLER_COM_PERM_PASSWORD)

        val callerSemPerm =
            usuarioFactory.create {
                it.email.set(CALLER_SEM_PERM_EMAIL)
                it.password.set(CALLER_SEM_PERM_PASSWORD)
            }
        callerSemPermUsername = callerSemPerm.username
        callerSemPermHeaders = loginAs(CALLER_SEM_PERM_EMAIL, CALLER_SEM_PERM_PASSWORD)

        val alvo =
            usuarioFactory.create {
                it.email.set(ALVO_EMAIL)
                it.password.set(ALVO_PASSWORD)
            }
        alvoUsername = alvo.username
    }

    @Test
    @DisplayName("200: Caller com USUARIO:EDITAR edita outro usuário")
    fun `caller com permissao edita outro usuario`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(username = null, email = "novo.alvo@test.com"),
                    callerComPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.email).isEqualTo("novo.alvo@test.com")
    }

    @Test
    @DisplayName("403: Caller sem USUARIO:EDITAR não pode editar outro usuário")
    fun `caller sem permissao nao pode editar outro usuario`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(AtualizarUsuarioRequest(username = null, email = "hack@test.com"), callerSemPermHeaders),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
    }

    @Test
    @DisplayName("200: Caller sem USUARIO:EDITAR pode editar a si mesmo (SpEL isSelf)")
    fun `caller sem permissao edita a si mesmo via spel`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(username = null, email = "self.novo@test.com"),
                    callerSemPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.email).isEqualTo("self.novo@test.com")
    }

    @Test
    @DisplayName("200: Caller renomeia o próprio username — PATCH com novo username ainda autorizado (SpEL por UUID)")
    fun `caller renomeia proprio username e patch com novo username permanece autorizado`() {
        val selfEmail = "self.rename@test.com"
        val selfPassword = "selfSenha123"
        val selfUsuario =
            usuarioFactory.create {
                it.email.set(selfEmail)
                it.password.set(selfPassword)
            }
        val selfHeaders = loginAs(selfEmail, selfPassword)
        val usernameOriginal = selfUsuario.username
        val usernameNovo = "novonome${System.nanoTime()}"

        val renameResponse =
            restTemplate.exchange(
                "$BASE_URL/$usernameOriginal",
                HttpMethod.PATCH,
                HttpEntity(AtualizarUsuarioRequest(username = usernameNovo, email = null), selfHeaders),
                UsuarioResponse::class.java,
            )
        assertThat(renameResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(renameResponse.body!!.username).isEqualTo(usernameNovo)

        val patchComNovoNomeResponse =
            restTemplate.exchange(
                "$BASE_URL/$usernameNovo",
                HttpMethod.PATCH,
                HttpEntity(AtualizarUsuarioRequest(username = null, email = "rename2@test.com"), selfHeaders),
                UsuarioResponse::class.java,
            )
        assertThat(patchComNovoNomeResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(patchComNovoNomeResponse.body!!.email).isEqualTo("rename2@test.com")
    }

    @Test
    @DisplayName("200: Self-edit altera nome e dataNascimento no Membro associado")
    fun `self-edit altera nome e dataNascimento`() {
        val dataNasc = LocalDate.of(2000, 6, 15)
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(nome = "Nome Editado", dataNascimento = dataNasc),
                    callerSemPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.nome).isEqualTo("Nome Editado")
        assertThat(response.body!!.dataNascimento).isEqualTo(dataNasc)
    }

    @Test
    @DisplayName("200: Admin com USUARIO:EDITAR altera nome de outro usuário")
    fun `admin altera nome de outro usuario`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(nome = "Nome por Admin"),
                    callerComPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.nome).isEqualTo("Nome por Admin")
    }

    @Test
    @DisplayName("400: dataNascimento no futuro é rejeitada pela validação @Past")
    fun `data nascimento futura e rejeitada`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(dataNascimento = LocalDate.now().plusDays(1)),
                    callerSemPermHeaders,
                ),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @DisplayName("400: nome com 1 caractere é rejeitado pela validação @Size(min=2)")
    fun `nome com 1 caractere e rejeitado`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(nome = "X"),
                    callerSemPermHeaders,
                ),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @DisplayName("400: email inválido é rejeitado pela validação @Email")
    fun `email invalido e rejeitado`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(email = "nao-e-um-email"),
                    callerSemPermHeaders,
                ),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @DisplayName("200: Superuser sem Membro pode receber PATCH com nome sem lançar exceção")
    fun `superuser sem membro ignora nome e dataNascimento silenciosamente`() {
        val superEmail = "super.nomed@test.com"
        val superPassword = "superSenha123"
        val superUsuario =
            usuarioFactory.create {
                it.email.set(superEmail)
                it.password.set(superPassword)
                it.superuser.set(true)
            }
        val superHeaders = loginAs(superEmail, superPassword)

        val response =
            restTemplate.exchange(
                "$BASE_URL/${superUsuario.username}",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(nome = "Super Nome", dataNascimento = LocalDate.of(1990, 1, 1)),
                    superHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.nome).isNull()
    }
}
