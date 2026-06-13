package com.demodash.backend.modules.gestaofinanceira.infrastructure.web

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.factory.CategoriaFinanceiraFactory
import com.demodash.backend.modules.gestaofinanceira.factory.TransacaoFactory
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.PontoSerieResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.ResumoFinanceiroResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TotalMensalResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TotalPorCategoriaResponse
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
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@DisplayName("GET /v1/financeiro/{resumo,por-categoria,serie-temporal,serie-mensal}")
class RelatorioFinanceiroControllerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var transacaoFactory: TransacaoFactory

    @Autowired
    private lateinit var categoriaFinanceiraFactory: CategoriaFinanceiraFactory

    private lateinit var leitorHeaders: HttpHeaders
    private lateinit var semPermHeaders: HttpHeaders
    private lateinit var leitorId: UUID

    private lateinit var categoriaMensalidade: CategoriaFinanceira
    private lateinit var categoriaDoacao: CategoriaFinanceira
    private lateinit var categoriaMaterial: CategoriaFinanceira
    private lateinit var categoriaTaxa: CategoriaFinanceira

    @BeforeEach
    fun setup() {
        val permLer = permissionFactory.create { it.nome.set(Permissao.FINANCEIRO_LER_TUDO.codigo) }

        val leitor =
            usuarioFactory.create {
                it.email.set("leitor-relatorio@test.com")
                it.password.set("senhaLeitor123")
            }
        val role = roleFactory.create { it.permissions.set(setOf(permLer)) }
        usuarioFactory.grantRole(leitor.id, role.id)
        leitorId = leitor.id
        leitorHeaders = loginAs("leitor-relatorio@test.com", "senhaLeitor123")
        resetLoginBuckets()

        usuarioFactory.create {
            it.email.set("semperm-relatorio@test.com")
            it.password.set("semPermSenha123")
        }
        semPermHeaders = loginAs("semperm-relatorio@test.com", "semPermSenha123")

        categoriaMensalidade =
            categoriaFinanceiraFactory.create {
                it.nome.set("Mensalidade")
                it.tipo.set(TipoTransacao.ENTRADA)
            }
        categoriaDoacao =
            categoriaFinanceiraFactory.create {
                it.nome.set("Doação")
                it.tipo.set(TipoTransacao.ENTRADA)
            }
        categoriaMaterial =
            categoriaFinanceiraFactory.create {
                it.nome.set("Material")
                it.tipo.set(TipoTransacao.SAIDA)
            }
        categoriaTaxa =
            categoriaFinanceiraFactory.create {
                it.nome.set("Taxa")
                it.tipo.set(TipoTransacao.SAIDA)
            }
    }

    private fun transacao(
        tipo: TipoTransacao,
        categoria: CategoriaFinanceira,
        valor: BigDecimal,
        data: LocalDate,
    ) = transacaoFactory.create {
        it.tipo.set(tipo)
        it.categoria.set(categoria)
        it.valor.set(valor)
        it.data.set(data)
        it.registradoPorId.set(leitorId)
    }

    @Nested
    @DisplayName("GET /v1/financeiro/resumo")
    inner class Resumo {
        @Test
        @DisplayName("Deve retornar saldo acumulado e totais do mês com 200")
        fun `deve retornar resumo com sucesso`() {
            transacao(TipoTransacao.ENTRADA, categoriaMensalidade, BigDecimal("1000.00"), LocalDate.of(2025, 5, 15))
            transacao(TipoTransacao.SAIDA, categoriaMaterial, BigDecimal("200.00"), LocalDate.of(2025, 5, 20))
            transacao(TipoTransacao.ENTRADA, categoriaDoacao, BigDecimal("300.00"), LocalDate.of(2025, 6, 5))
            transacao(TipoTransacao.SAIDA, categoriaTaxa, BigDecimal("100.00"), LocalDate.of(2025, 6, 10))

            val response =
                restTemplate.exchange(
                    "/v1/financeiro/resumo?mes=2025-06",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    ResumoFinanceiroResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body!!.totalReceitas).isEqualByComparingTo(BigDecimal("300.00"))
            assertThat(response.body!!.totalDespesas).isEqualByComparingTo(BigDecimal("100.00"))
            assertThat(response.body!!.saldoAcumulado).isEqualByComparingTo(BigDecimal("1000.00"))
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:LER_TUDO")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/financeiro/resumo?mes=2025-06",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET /v1/financeiro/por-categoria")
    inner class PorCategoria {
        @Test
        @DisplayName("Deve agrupar totais por categoria no mês com 200")
        fun `deve retornar totais por categoria com sucesso`() {
            transacao(TipoTransacao.SAIDA, categoriaMaterial, BigDecimal("100.00"), LocalDate.of(2025, 6, 1))
            transacao(TipoTransacao.SAIDA, categoriaMaterial, BigDecimal("50.00"), LocalDate.of(2025, 6, 2))
            transacao(TipoTransacao.SAIDA, categoriaTaxa, BigDecimal("30.00"), LocalDate.of(2025, 6, 3))
            transacao(TipoTransacao.ENTRADA, categoriaMensalidade, BigDecimal("500.00"), LocalDate.of(2025, 6, 4))

            val response =
                restTemplate.exchange(
                    "/v1/financeiro/por-categoria?tipo=SAIDA&mes=2025-06",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<List<TotalPorCategoriaResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            val porCategoria = response.body!!.associate { it.categoriaId to it.total }
            assertThat(porCategoria[categoriaMaterial.id]).isEqualByComparingTo(BigDecimal("150.00"))
            assertThat(porCategoria[categoriaTaxa.id]).isEqualByComparingTo(BigDecimal("30.00"))
            assertThat(porCategoria).doesNotContainKey(categoriaMensalidade.id)
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:LER_TUDO")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/financeiro/por-categoria?tipo=SAIDA&mes=2025-06",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET /v1/financeiro/serie-temporal")
    inner class SerieTemporal {
        @Test
        @DisplayName("Deve retornar série diária densa (zero-fill) com 200")
        fun `deve retornar serie diaria com zero-fill`() {
            transacao(TipoTransacao.ENTRADA, categoriaMensalidade, BigDecimal("100.00"), LocalDate.of(2025, 6, 1))
            transacao(TipoTransacao.ENTRADA, categoriaDoacao, BigDecimal("50.00"), LocalDate.of(2025, 6, 3))

            val response =
                restTemplate.exchange(
                    "/v1/financeiro/serie-temporal?tipo=ENTRADA&granularidade=DIA&inicio=2025-06-01&fim=2025-06-03",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<List<PontoSerieResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).hasSize(3)
            assertThat(response.body!!.map { it.periodo }).containsExactly(
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 2),
                LocalDate.of(2025, 6, 3),
            )
            assertThat(response.body!!.map { it.total }).containsExactly(
                BigDecimal("100.00"),
                BigDecimal.ZERO,
                BigDecimal("50.00"),
            )
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:LER_TUDO")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/financeiro/serie-temporal?tipo=ENTRADA&granularidade=DIA&inicio=2025-06-01&fim=2025-06-03",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }

    @Nested
    @DisplayName("GET /v1/financeiro/serie-mensal")
    inner class SerieMensal {
        @Test
        @DisplayName("Deve retornar série mensal densa (zero-fill) com receitas e despesas com 200")
        fun `deve retornar serie mensal com zero-fill`() {
            transacao(TipoTransacao.ENTRADA, categoriaMensalidade, BigDecimal("1000.00"), LocalDate.of(2025, 1, 10))
            transacao(TipoTransacao.SAIDA, categoriaMaterial, BigDecimal("300.00"), LocalDate.of(2025, 3, 10))

            val response =
                restTemplate.exchange(
                    "/v1/financeiro/serie-mensal?inicio=2025-01&fim=2025-03",
                    HttpMethod.GET,
                    HttpEntity<Void>(leitorHeaders),
                    object : ParameterizedTypeReference<List<TotalMensalResponse>>() {},
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
            assertThat(response.body).hasSize(3)
            assertThat(response.body!!.map { it.mes }).containsExactly("2025-01", "2025-02", "2025-03")
            assertThat(response.body!!.map { it.totalReceitas }).containsExactly(
                BigDecimal("1000.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
            )
            assertThat(response.body!!.map { it.totalDespesas }).containsExactly(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal("300.00"),
            )
        }

        @Test
        @DisplayName("Deve retornar 403 sem permissão FINANCEIRO:LER_TUDO")
        fun `deve retornar 403 sem permissao`() {
            val response =
                restTemplate.exchange(
                    "/v1/financeiro/serie-mensal?inicio=2025-01&fim=2025-03",
                    HttpMethod.GET,
                    HttpEntity<Void>(semPermHeaders),
                    ApiErrorResponse::class.java,
                )

            assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
        }
    }
}
