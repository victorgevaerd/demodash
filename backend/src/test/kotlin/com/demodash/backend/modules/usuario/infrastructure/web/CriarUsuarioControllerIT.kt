package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.time.LocalDate
import java.util.UUID

@DisplayName("POST /v1/usuarios")
class CriarUsuarioControllerIT : BaseIntegrationTest() {
    companion object {
        private const val BASE_URL = "/v1/usuarios"
        private const val ADMIN_EMAIL = "admin@test.com"
        private const val ADMIN_PASSWORD = "adminSenha123"
        private const val CALLER_EMAIL = "caller@test.com"
        private const val CALLER_PASSWORD = "callerSenha123"
        private const val CALLER_COM_ATRIBUIR_EMAIL = "callercomattr@test.com"
        private const val CALLER_COM_ATRIBUIR_PASSWORD = "callerComAttr123"
        private const val SEM_PERM_EMAIL = "semperm@test.com"
        private const val SEM_PERM_PASSWORD = "semPermSenha123"
    }

    private lateinit var adminHeaders: HttpHeaders
    private lateinit var callerHeaders: HttpHeaders
    private lateinit var callerComAtribuirRoleHeaders: HttpHeaders
    private lateinit var semPermissaoHeaders: HttpHeaders
    private lateinit var roleTesoureiro: Role

    @BeforeEach
    fun setup() {
        usuarioFactory.create {
            it.superuser.set(true)
            it.email.set(ADMIN_EMAIL)
            it.password.set(ADMIN_PASSWORD)
        }
        adminHeaders = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD)

        // Caller com apenas USUARIO:CRIAR (sem ATRIBUIR_ROLE)
        val permCriar = permissionFactory.create { it.nome.set(Permissao.USUARIO_CRIAR.codigo) }
        val roleComPermissao = roleFactory.create { it.permissions.set(setOf(permCriar)) }
        val callerUsuario =
            usuarioFactory.create {
                it.email.set(CALLER_EMAIL)
                it.password.set(CALLER_PASSWORD)
            }
        usuarioFactory.grantRole(callerUsuario.id, roleComPermissao.id)
        callerHeaders = loginAs(CALLER_EMAIL, CALLER_PASSWORD)

        // Caller com USUARIO:CRIAR + USUARIO:ATRIBUIR_ROLE (mas não superuser)
        val permAtribuir = permissionFactory.create { it.nome.set(Permissao.USUARIO_ATRIBUIR_ROLE.codigo) }
        val roleComAtribuir = roleFactory.create { it.permissions.set(setOf(permCriar, permAtribuir)) }
        val callerComAtribuirUsuario =
            usuarioFactory.create {
                it.email.set(CALLER_COM_ATRIBUIR_EMAIL)
                it.password.set(CALLER_COM_ATRIBUIR_PASSWORD)
            }
        usuarioFactory.grantRole(callerComAtribuirUsuario.id, roleComAtribuir.id)
        callerComAtribuirRoleHeaders = loginAs(CALLER_COM_ATRIBUIR_EMAIL, CALLER_COM_ATRIBUIR_PASSWORD)

        usuarioFactory.create {
            it.email.set(SEM_PERM_EMAIL)
            it.password.set(SEM_PERM_PASSWORD)
        }
        semPermissaoHeaders = loginAs(SEM_PERM_EMAIL, SEM_PERM_PASSWORD)

        roleTesoureiro = roleFactory.create { it.nome.set("Tesoureiro") }
    }

    private fun criarRequest(
        username: String = "novomembro",
        email: String = "novomembro@test.com",
        nome: String = "Novo Membro",
        idDeMolay: String = "DM0001",
        dataNascimento: LocalDate = LocalDate.of(2000, 3, 15),
        dataIniciacao: LocalDate = LocalDate.of(2018, 6, 1),
        dataElevacao: LocalDate? = null,
        roleIds: Set<UUID> = setOf(roleTesoureiro.id),
    ) = CriarUsuarioRequest(
        username = username,
        email = email,
        nome = nome,
        idDeMolay = idDeMolay,
        dataNascimento = dataNascimento,
        dataIniciacao = dataIniciacao,
        dataElevacao = dataElevacao,
        roleIds = roleIds,
    )

    @Nested
    @DisplayName("Autorização")
    inner class Autorizacao {
        @Test
        @DisplayName("401: Deve rejeitar requisição sem autenticação")
        fun `deve rejeitar sem autenticacao`() {
            val response =
                restTemplate.postForEntity(
                    BASE_URL,
                    criarRequest(),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
            assertThat(response.body!!.errorCode).isEqualTo("UNAUTHORIZED")
        }

        @Test
        @DisplayName("403: Deve rejeitar usuário autenticado sem USUARIO:CRIAR")
        fun `deve rejeitar sem permissao usuario criar`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(), semPermissaoHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("ACCESS_DENIED")
        }
    }

    @Nested
    @DisplayName("Validação de campos")
    inner class Validacao {
        @Test
        @DisplayName("400: Deve rejeitar username inválido (fora do padrão)")
        fun `deve rejeitar username invalido`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(username = "Username Inválido!"), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDATION_ERROR")
        }

        @Test
        @DisplayName("400: Deve rejeitar dataNascimento no futuro")
        fun `deve rejeitar dataNascimento no futuro`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(dataNascimento = LocalDate.now().plusDays(1)), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDATION_ERROR")
        }

        @Test
        @DisplayName("400: Deve rejeitar roleIds vazio")
        fun `deve rejeitar roleIds vazio`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(roleIds = emptySet()), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
            assertThat(response.body!!.errorCode).isEqualTo("VALIDATION_ERROR")
        }
    }

    @Nested
    @DisplayName("Conflitos de unicidade")
    inner class Conflitos {
        @Test
        @DisplayName("409: Deve rejeitar username já existente")
        fun `deve rejeitar username duplicado`() {
            usuarioFactory.create { it.username.set("membroexistente") }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(
                        criarRequest(username = "membroexistente", email = "outro@test.com", idDeMolay = "DM0099"),
                        adminHeaders,
                    ),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("USERNAME_DUPLICADO")
            assertThat(response.body!!.userAction).contains("nome de usuário")
        }

        @Test
        @DisplayName("409: Deve rejeitar email já em uso por outro membro")
        fun `deve rejeitar email duplicado de membro`() {
            membroFactory.create { it.email.set("conflito.email@test.com") }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(email = "conflito.email@test.com"), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("EMAIL_DUPLICADO")
            assertThat(response.body!!.userAction).contains("e-mail")
        }

        @Test
        @DisplayName("409: Deve rejeitar ID DeMolay já em uso")
        fun `deve rejeitar idDeMolay duplicado`() {
            membroFactory.create { it.idDeMolay.set("DM9999") }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(idDeMolay = "DM9999"), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
            assertThat(response.body!!.errorCode).isEqualTo("ID_DEMOLAY_DUPLICADO")
            assertThat(response.body!!.userAction).contains("ID DeMolay")
        }
    }

    @Nested
    @DisplayName("Erros de negócio")
    inner class ErrosNegocio {
        @Test
        @DisplayName("404: Deve rejeitar roleId inexistente")
        fun `deve rejeitar roleId inexistente`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(roleIds = setOf(UUID.randomUUID())), adminHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
            assertThat(response.body!!.errorCode).isEqualTo("RESOURCE_NOT_FOUND")
        }

        @Test
        @DisplayName("201: Caller com ATRIBUIR_ROLE pode atribuir role de sistema")
        fun `caller com atribuir role pode atribuir role sistema`() {
            val roleSistema = roleFactory.create { it.sistema.set(true) }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(
                        criarRequest(
                            username = "membrocomsistema",
                            email = "membrocomsistema@test.com",
                            idDeMolay = "DM0003",
                            roleIds = setOf(roleSistema.id),
                        ),
                        callerComAtribuirRoleHeaders,
                    ),
                    UsuarioResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.ativo).isFalse()
        }

        @Test
        @DisplayName("403: Caller com ATRIBUIR_ROLE não pode atribuir role com permission-sistema")
        fun `nao superuser nao pode atribuir role com permission sistema`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(
                        criarRequest(
                            username = "membropermsis",
                            email = "membropermsis@test.com",
                            idDeMolay = "DM0004",
                            roleIds = setOf(roleComPermSistema.id),
                        ),
                        callerComAtribuirRoleHeaders,
                    ),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
            assertThat(response.body!!.errorCode).isEqualTo("PERMISSAO_SISTEMA_REQUER_ADMIN")
        }

        @Test
        @DisplayName("201: Caller sem ATRIBUIR_ROLE recebe roles padrão (payload ignorado)")
        fun `caller sem atribuir role recebe roles padrao`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }

            // Caller tem apenas USUARIO:CRIAR; payload com role-sistema é ignorado pelo backend
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(
                        criarRequest(
                            username = "membropadsem",
                            email = "membropadsem@test.com",
                            idDeMolay = "DM0099",
                            roleIds = setOf(roleComPermSistema.id),
                        ),
                        callerHeaders,
                    ),
                    UsuarioResponse::class.java,
                )

            // Backend usa roles default em vez do payload → criação bem-sucedida
            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.ativo).isFalse()
        }

        @Test
        @DisplayName("201: Superuser pode atribuir role com permission-sistema")
        fun `superuser pode atribuir role com permission sistema`() {
            val permSistema = permissionFactory.create { it.sistema.set(true) }
            val roleComPermSistema = roleFactory.create { it.permissions.set(setOf(permSistema)) }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(
                        criarRequest(
                            username = "membrosuperusr",
                            email = "membrosuperusr@test.com",
                            idDeMolay = "DM0005",
                            roleIds = setOf(roleComPermSistema.id),
                        ),
                        adminHeaders,
                    ),
                    UsuarioResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.ativo).isFalse()
        }
    }

    @Nested
    @DisplayName("Criação com sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("201: Superuser deve criar usuário com ativo=false e email de ativação enviado")
        fun `superuser cria usuario com email de ativacao`() {
            mailpitTestClient.limparCaixaDeEntrada()
            val request = criarRequest()
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(request, adminHeaders),
                    UsuarioResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body).isNotNull.satisfies({ body ->
                assertThat(body!!.username).isEqualTo("novomembro")
                assertThat(body.email).isEqualTo("novomembro@test.com")
                assertThat(body.ativo).isFalse()
            })

            val email = mailpitTestClient.aguardarMensagemPara("novomembro@test.com")
            assertThat(email).isNotNull()
            assertThat(email!!.assunto).isEqualTo("Ative sua conta DeMoDash")
            assertThat(email.paraPrincipal()).isEqualTo("novomembro@test.com")
            assertThat(email.remetentePrincipal()).isEqualTo("test@demodash.test")

            val detalhe = mailpitTestClient.buscarMensagem(email.id)
            assertThat(detalhe.text).contains("http://localhost:3000/ativar?token=")
        }

        @Test
        @DisplayName("201: Não-superuser com USUARIO:CRIAR deve criar usuário com sucesso")
        fun `caller com permissao cria usuario`() {
            val request = criarRequest(username = "membrocaller", email = "membrocaller@test.com", idDeMolay = "DM0002")
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(request, callerHeaders),
                    UsuarioResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.ativo).isFalse()
        }

        @Test
        @DisplayName("201: Superuser pode atribuir role de sistema")
        fun `superuser pode atribuir role sistema`() {
            val roleSistema = roleFactory.create { it.sistema.set(true) }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    HttpEntity(criarRequest(roleIds = setOf(roleSistema.id)), adminHeaders),
                    UsuarioResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
            assertThat(response.body!!.ativo).isFalse()
        }
    }
}
