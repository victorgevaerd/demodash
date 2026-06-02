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

@Suppress("LongMethod")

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
    @DisplayName("200: Caller com USUARIO:EDITAR edita nome de outro usuário")
    fun `caller com permissao edita outro usuario`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(nome = "Nome Editado pelo Admin"),
                    callerComPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.nome).isEqualTo("Nome Editado pelo Admin")
    }

    @Test
    @DisplayName("403: Caller sem USUARIO:EDITAR não pode editar outro usuário")
    fun `caller sem permissao nao pode editar outro usuario`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(AtualizarUsuarioRequest(nome = "Tentativa Hack"), callerSemPermHeaders),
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
                    AtualizarUsuarioRequest(nome = "Self Nome Editado"),
                    callerSemPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.nome).isEqualTo("Self Nome Editado")
    }

    @Test
    @DisplayName("403: Self-user sem USUARIO:EDITAR não pode renomear o próprio username")
    fun `self-user sem permissao nao pode renomear o proprio username`() {
        val usernameNovo = "novonome${System.nanoTime()}"
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(username = usernameNovo),
                    callerSemPermHeaders,
                ),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
    }

    @Test
    @DisplayName("200: Admin com USUARIO:EDITAR pode renomear outro usuário")
    fun `admin com permissao pode renomear outro usuario`() {
        val usernameNovo = "adminrenomeia${System.nanoTime()}"
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(username = usernameNovo),
                    callerComPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.username).isEqualTo(usernameNovo)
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

    @Test
    @DisplayName("200: Admin com USUARIO:EDITAR edita idDeMolay, dataIniciacao e dataElevacao")
    fun `admin edita campos organizacionais do membro`() {
        val novoIdDeMolay = "DM-NOVO-${System.nanoTime()}"
        val novaIniciacao = LocalDate.of(2018, 3, 10)
        val novaElevacao = LocalDate.of(2020, 5, 20)

        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(
                        idDeMolay = novoIdDeMolay,
                        dataIniciacao = novaIniciacao,
                        dataElevacao = novaElevacao,
                    ),
                    callerComPermHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.idDeMolay).isEqualTo(novoIdDeMolay)
        assertThat(response.body!!.dataIniciacao).isEqualTo(novaIniciacao)
        assertThat(response.body!!.dataElevacao).isEqualTo(novaElevacao)
    }

    @Test
    @DisplayName("409: Admin recebe ID_DEMOLAY_DUPLICADO ao usar idDeMolay de outro membro")
    fun `admin recebe 409 ao usar idDeMolay de outro membro`() {
        val idDuplicado = "DM-DUPLICADO-99"
        val membroDuplicado = membroFactory.create { it.idDeMolay.set(idDuplicado) }
        usuarioFactory.create { it.membroId.set(membroDuplicado.id) }

        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(AtualizarUsuarioRequest(idDeMolay = idDuplicado), callerComPermHeaders),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
        assertThat(response.body!!.errorCode).isEqualTo("ID_DEMOLAY_DUPLICADO")
    }

    @Test
    @DisplayName("400: dataElevacao anterior à dataIniciacao é rejeitada")
    fun `dataElevacao anterior a dataIniciacao e rejeitada`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(
                        dataIniciacao = LocalDate.of(2020, 1, 1),
                        dataElevacao = LocalDate.of(2019, 12, 31),
                    ),
                    callerComPermHeaders,
                ),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
        assertThat(response.body!!.errorCode).isEqualTo("VALIDACAO")
    }

    @Test
    @DisplayName("403: Self-user sem USUARIO:EDITAR não pode alterar idDeMolay")
    fun `self-user sem permissao nao pode alterar idDeMolay`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$callerSemPermUsername",
                HttpMethod.PATCH,
                HttpEntity(
                    AtualizarUsuarioRequest(idDeMolay = "DM-HACK"),
                    callerSemPermHeaders,
                ),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
    }

    @Test
    @DisplayName("200: Superuser sem Membro ignora idDeMolay, dataIniciacao e dataElevacao silenciosamente")
    fun `superuser sem membro ignora campos organizacionais silenciosamente`() {
        val superEmail = "super.org@test.com"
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
                    AtualizarUsuarioRequest(
                        idDeMolay = "DM-SUPER",
                        dataIniciacao = LocalDate.of(2018, 1, 1),
                        dataElevacao = LocalDate.of(2020, 1, 1),
                    ),
                    superHeaders,
                ),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.idDeMolay).isNull()
        assertThat(response.body!!.dataIniciacao).isNull()
        assertThat(response.body!!.dataElevacao).isNull()
    }

    @Test
    @DisplayName("200: Admin com USUARIO:EDITAR (sem LER_COMPLETO) vê idDeMolay e datas no GET")
    fun `admin com USUARIO_EDITAR ve campos sensiveis no get`() {
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.GET,
                HttpEntity<Unit>(callerComPermHeaders),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.idDeMolay).isNotNull()
        assertThat(response.body!!.dataIniciacao).isNotNull()
        assertThat(response.body!!.dataNascimento).isNotNull()
    }

    @Test
    @DisplayName("200: Campo 'email' enviado no JSON é ignorado silenciosamente (email é imutável)")
    fun `email no body e ignorado silenciosamente`() {
        val emailOriginal = ALVO_EMAIL
        val body = mapOf("email" to "tentativa.mudanca@test.com", "nome" to "Nome Editado")
        val response =
            restTemplate.exchange(
                "$BASE_URL/$alvoUsername",
                HttpMethod.PATCH,
                HttpEntity(body, callerComPermHeaders),
                UsuarioResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.email).isEqualTo(emailOriginal)
        assertThat(response.body!!.nome).isEqualTo("Nome Editado")
    }
}
