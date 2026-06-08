package com.demodash.backend.modules.transparencia.application

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.transparencia.application.impl.ConsultarResumoFinanceiroService
import com.demodash.backend.modules.transparencia.application.port.ConsultarResumoFinanceiroUseCase
import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.transparencia.domain.model.TotalMensal
import com.demodash.backend.modules.transparencia.domain.model.TotalPorCategoria
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroFiltros
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@ExtendWith(MockitoExtension::class)
@DisplayName("ConsultarResumoFinanceiroService")
class ConsultarResumoFinanceiroServiceTest {
    @Mock
    private lateinit var resumoFinanceiroRepository: ResumoFinanceiroRepository

    private lateinit var service: ConsultarResumoFinanceiroService

    @BeforeEach
    fun setup() {
        service = ConsultarResumoFinanceiroService(resumoFinanceiroRepository)
    }

    private fun buildResumo(
        totalEntradas: BigDecimal = BigDecimal("500.00"),
        totalSaidas: BigDecimal = BigDecimal("200.00"),
    ) = ResumoFinanceiro(
        totalEntradas = totalEntradas,
        totalSaidas = totalSaidas,
        saldo = totalEntradas.subtract(totalSaidas),
        porCategoria =
            listOf(
                TotalPorCategoria(categoria = CategoriaTransacao.MENSALIDADE, total = BigDecimal("300.00")),
                TotalPorCategoria(categoria = CategoriaTransacao.EVENTO, total = BigDecimal("200.00")),
            ),
        serieMensal =
            listOf(
                TotalMensal(
                    mes = YearMonth.of(2026, 1),
                    entradas = BigDecimal("250.00"),
                    saidas = BigDecimal("100.00"),
                ),
                TotalMensal(
                    mes = YearMonth.of(2026, 2),
                    entradas = BigDecimal("250.00"),
                    saidas = BigDecimal("100.00"),
                ),
            ),
    )

    @Nested
    @DisplayName("Cenários de sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve delegar ao repositório e retornar o resumo sem modificação")
        fun `deve retornar resumo do repositorio`() {
            val resumoEsperado = buildResumo()
            whenever(resumoFinanceiroRepository.consultar(any())).thenReturn(resumoEsperado)

            val command =
                ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand(
                    filtros = ResumoFinanceiroFiltros(null, null, null, null),
                )

            val result = service.execute(command)

            assertThat(result).isEqualTo(resumoEsperado)
            assertThat(result.totalEntradas).isEqualByComparingTo(BigDecimal("500.00"))
            assertThat(result.totalSaidas).isEqualByComparingTo(BigDecimal("200.00"))
            assertThat(result.saldo).isEqualByComparingTo(BigDecimal("300.00"))
        }

        @Test
        @DisplayName("Deve passar os filtros corretamente ao repositório")
        fun `deve passar filtros ao repositorio`() {
            val filtros =
                ResumoFinanceiroFiltros(
                    dataInicio = LocalDate.of(2026, 1, 1),
                    dataFim = LocalDate.of(2026, 6, 30),
                    tipo = TipoTransacao.ENTRADA,
                    categoria = CategoriaTransacao.MENSALIDADE,
                )
            val resumo = buildResumo()
            whenever(resumoFinanceiroRepository.consultar(filtros)).thenReturn(resumo)

            val command = ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand(filtros = filtros)
            val result = service.execute(command)

            assertThat(result).isEqualTo(resumo)
        }

        @Test
        @DisplayName("Deve retornar resumo com listas vazias quando não há dados")
        fun `deve retornar resumo sem dados`() {
            val resumoVazio =
                ResumoFinanceiro(
                    totalEntradas = BigDecimal.ZERO,
                    totalSaidas = BigDecimal.ZERO,
                    saldo = BigDecimal.ZERO,
                    porCategoria = emptyList(),
                    serieMensal = emptyList(),
                )
            whenever(resumoFinanceiroRepository.consultar(any())).thenReturn(resumoVazio)

            val result =
                service.execute(
                    ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand(
                        filtros = ResumoFinanceiroFiltros(null, null, null, null),
                    ),
                )

            assertThat(result.totalEntradas).isEqualByComparingTo(BigDecimal.ZERO)
            assertThat(result.porCategoria).isEmpty()
            assertThat(result.serieMensal).isEmpty()
        }
    }
}
