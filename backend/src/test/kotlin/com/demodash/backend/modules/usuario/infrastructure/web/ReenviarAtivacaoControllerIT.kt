package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.time.LocalDate

@DisplayName("POST /v1/usuarios/{username}/reenviar-ativacao")
class ReenviarAtivacaoControllerIT : BaseIntegrationTest() {
    companion object {
        private const val ADMIN_EMAIL = "admin.reenvio@test.com"
        private const val ADMIN_PASSWORD = "adminSenha123"
        private const val CALLER_EMAIL = "caller.reenvio@test.com"
        private const val CALLER_PASSWORD = "callerSenha123"
        private const val SEM_PERM_EMAIL = "semperm.reenvio@test.com"
        private const val SEM_PERM_PASSWORD = "semPermSenha123"
        private const val INATIVO_USERNAME = "membroinativo"
    }

    private lateinit var adminHeaders: HttpHeaders
    private lateinit var callerHeaders: HttpHeaders
    private lateinit var semPermissaoHeaders: HttpHeaders
    private lateinit var adminUsuario: Usuario

    @BeforeEach
    fun setup() {
        adminUsuario =
            usuarioFactory.create {
                it.superuser.set(true)
                it.email.set(ADMIN_EMAIL)
                it.password.set(ADMIN_PASSWORD)
            }
        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)

        val permReenviar = permissionFactory.create { it.nome.set(Permissao.USUARIO_REENVIAR_ATIVACAO.codigo) }
        val roleComPermissao = roleFactory.create { it.permissions.set(setOf(permReenviar)) }
        val callerUsuario =
            usuarioFactory.create {
                it.email.set(CALLER_EMAIL)
                it.password.set(CALLER_PASSWORD)
            }
        usuarioFactory.grantRole(callerUsuario.id, roleComPermissao.id)
        callerHeaders = loginAs(CALLER_EMAIL, CALLER_PASSWORD)

        usuarioFactory.create {
            it.email.set(SEM_PERM_EMAIL)
            it.password.set(SEM_PERM_PASSWORD)
        }
        semPermissaoHeaders = loginAs(SEM_PERM_EMAIL, SEM_PERM_PASSWORD)

        val roleTesoureiro = roleFactory.create { it.nome.set("Tesoureiro") }
        mailpitTestClient.limparCaixaDeEntrada()
        restTemplate.exchange(
            "/v1/usuarios",
            HttpMethod.POST,
            HttpEntity(
                CriarUsuarioRequest(
                    username = INATIVO_USERNAME,
                    email = "membroinativo@test.com",
                    nome = "Membro Inativo",
                    idDeMolay = "DM9999",
                    dataNascimento = LocalDate.of(2000, 1, 1),
                    dataIniciacao = LocalDate.of(2018, 6, 1),
                    dataElevacao = null,
                    roleIds = setOf(roleTesoureiro.id),
                ),
                adminHeaders,
            ),
            Void::class.java,
        )
    }

    @Test
    @DisplayName("204: Superuser reenvia ativação com sucesso")
    fun `superuser reenvia ativacao com sucesso`() {
        mailpitTestClient.limparCaixaDeEntrada()
        val response =
            restTemplate.exchange(
                "/v1/usuarios/$INATIVO_USERNAME/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                Void::class.java,
            )
        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        val ultima = mailpitTestClient.aguardarMensagemPara("membroinativo@test.com")
        assertThat(ultima).isNotNull()
    }

    @Test
    @DisplayName("204: Usuário com USUARIO:REENVIAR_ATIVACAO reenvia com sucesso")
    fun `caller com permissao reenvia com sucesso`() {
        mailpitTestClient.limparCaixaDeEntrada()
        val response =
            restTemplate.exchange(
                "/v1/usuarios/$INATIVO_USERNAME/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(callerHeaders),
                Void::class.java,
            )
        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
    }

    @Test
    @DisplayName("403: Usuário sem USUARIO:REENVIAR_ATIVACAO recebe Forbidden")
    fun `usuario sem permissao recebe Forbidden`() {
        val response =
            restTemplate.exchange(
                "/v1/usuarios/$INATIVO_USERNAME/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(semPermissaoHeaders),
                ApiErrorResponse::class.java,
            )
        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
    }

    @Test
    @DisplayName("404: Username inexistente retorna Not Found")
    fun `username inexistente retorna Not Found`() {
        val response =
            restTemplate.exchange(
                "/v1/usuarios/usuarioQueNaoExiste/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                ApiErrorResponse::class.java,
            )
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_NOT_FOUND")
    }

    @Test
    @DisplayName("409: Usuário já ativo retorna Conflict")
    fun `usuario ja ativo retorna Conflict`() {
        val response =
            restTemplate.exchange(
                "/v1/usuarios/${adminUsuario.username}/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(adminHeaders),
                ApiErrorResponse::class.java,
            )
        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
        assertThat(response.body!!.errorCode).isEqualTo("USUARIO_JA_ATIVO")
    }

    @Test
    @DisplayName("403: Caller não-superuser com USUARIO:REENVIAR_ATIVACAO não pode reenviar para superusuário")
    fun `nao-superuser nao pode reenviar ativacao para superusuario`() {
        val superusuarioInativo =
            usuarioFactory.create {
                it.superuser.set(true)
                it.pendenteAtivacao.set(true)
            }

        val response =
            restTemplate.exchange(
                "/v1/usuarios/${superusuarioInativo.username}/reenviar-ativacao",
                HttpMethod.POST,
                HttpEntity<Void>(callerHeaders),
                ApiErrorResponse::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
    }
}
