package com.demodash.backend.modules.transparencia.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.factory.TransacaoFactory
import com.demodash.backend.modules.transparencia.infrastructure.web.dto.ResumoFinanceiroResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@DisplayName("GET /v1/transparencia/financeiro/resumo")
class TransparenciaControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var transacaoFactory: TransacaoFactory

    companion object {
        private const val BASE_URL = "/v1/transparencia/financeiro/resumo"
    }

    private lateinit var leitorHeaders: HttpHeaders
    private lateinit var semPermHeaders: HttpHeaders
    private lateinit var leitorId: UUID

    @BeforeEach
    fun setup() {
        val permTransparencia = permissionFactory.create { it.nome.set(Permissao.TRANSPARENCIA_LER.codigo) }

        fun criarComPerms(
            email: String,
            password: String,
            perms: Set<com.demodash.backend.modules.role.domain.model.Permission>,
        ): Pair<UUID, HttpHeaders> {
            val usuario =
                usuarioFactory.create {
                    it.email.set(email)
                    it.password.set(password)
                }
            val role = roleFactory.create { it.permissions.set(perms) }
            usuarioFactory.grantRole(usuario.id, role.id)
            return usuario.id to loginAs(email, password)
        }

        leitorId =
            criarComPerms("leitor@transparencia.test", "senhaLeitor123", setOf(permTransparencia))
                .also { leitorHeaders = it.second }
                .first

        usuarioFactory.create {
            it.email.set("semperm@transparencia.test")
            it.password.set("semPermSenha123")
        }
        semPermHeaders = loginAs("semperm@transparencia.test", "semPermSenha123")
    }

    @Nested
    @DisplayName("Cenários de sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve retornar 200 com resumo agregado correto")
        fun `deve retornar resumo com valores agregados corretos`() {
            // Semeia 2 entradas e 1 saída
            transacaoFactory.create {
                it.tipo.set(TipoTransacao.ENTRADA)
                it.valor.set(BigDecimal("300.00"))
                it.categoria.set(CategoriaTransacao.MENSALIDADE)
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2026, 1, 15))
            }
            transacaoFactory.create {
                it.tipo.set(TipoTransacao.ENTRADA)
                it.valor.set(BigDecimal("200.00"))
                it.categoria.set(CategoriaTransacao.EVENTO)
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2026, 2, 10))
            }
            transacaoFactory.create {
                it.tipo.set(TipoTransacao.SAIDA)
                it.valor.set(BigDecimal("100.00"))
                it.categoria.set(CategoriaTransacao.MATERIAL)
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2026, 1, 20))
            }

            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    ResumoFinanceiroResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            val body = response.body!!
            assertThat(body.totalEntradas).isEqualByComparingTo(BigDecimal("500.00"))
            assertThat(body.totalSaidas).isEqualByComparingTo(BigDecimal("100.00"))
            assertThat(body.saldo).isEqualByComparingTo(BigDecimal("400.00"))
            assertThat(body.porCategoria).hasSize(3)
            assertThat(body.serieMensal).hasSize(2) // Janeiro e Fevereiro
        }

        @Test
        @DisplayName("Deve filtrar por período corretamente")
        fun `deve filtrar por periodo`() {
            transacaoFactory.create {
                it.tipo.set(TipoTransacao.ENTRADA)
                it.valor.set(BigDecimal("500.00"))
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2025, 12, 1)) // fora do período
            }
            transacaoFactory.create {
                it.tipo.set(TipoTransacao.ENTRADA)
                it.valor.set(BigDecimal("100.00"))
                it.registradoPorId.set(leitorId)
                it.data.set(LocalDate.of(2026, 3, 15)) // dentro do período
            }

            val response =
                restTemplate.exchange(
                    "$BASE_URL?dataInicio=2026-01-01&dataFim=2026-06-30",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    ResumoFinanceiroResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.totalEntradas).isEqualByComparingTo(BigDecimal("100.00"))
        }

        @Test
        @DisplayName("Deve retornar 200 com zeros quando não há transações")
        fun `deve retornar zeros sem transacoes`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    ResumoFinanceiroResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            val body = response.body!!
            assertThat(body.totalEntradas).isEqualByComparingTo(BigDecimal.ZERO)
            assertThat(body.totalSaidas).isEqualByComparingTo(BigDecimal.ZERO)
            assertThat(body.saldo).isEqualByComparingTo(BigDecimal.ZERO)
            assertThat(body.porCategoria).isEmpty()
            assertThat(body.serieMensal).isEmpty()
        }
    }

    @Nested
    @DisplayName("Cenários de autorização")
    inner class Autorizacao {
        @Test
        @DisplayName("Deve retornar 403 sem permissão TRANSPARENCIA:LER")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }

        @Test
        @DisplayName("Deve retornar 401 sem autenticação")
        fun `deve retornar 401 sem autenticacao`() {
            val response =
                restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    HttpEntity<Void>(HttpHeaders()),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.UNAUTHORIZED)
        }
    }
}
