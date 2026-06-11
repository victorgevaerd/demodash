package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.gestaofinanceira.application.impl.ConsultarSerieMensalService
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieMensalUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoMensalBruto
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@ExtendWith(MockitoExtension::class)
@DisplayName("ConsultarSerieMensalService")
class ConsultarSerieMensalServiceTest {
    @Mock
    private lateinit var transacaoRepository: TransacaoRepository

    private lateinit var service: ConsultarSerieMensalService

    @BeforeEach
    fun setup() {
        service = ConsultarSerieMensalService(transacaoRepository)
    }

    @Test
    @DisplayName("Mescla receitas e despesas por mês e preenche com zero meses sem transação")
    fun `deve mesclar receitas e despesas por mes com zero-fill`() {
        val inicio = YearMonth.of(2025, 1)
        val fim = YearMonth.of(2025, 3)
        val inicioData = LocalDate.of(2025, 1, 1)
        val fimData = LocalDate.of(2025, 3, 31)

        whenever(transacaoRepository.somarPorMes(TipoTransacao.ENTRADA, inicioData, fimData))
            .thenReturn(
                listOf(
                    PontoMensalBruto(2025, 1, BigDecimal("1000.00")),
                    PontoMensalBruto(2025, 3, BigDecimal("500.00")),
                ),
            )
        whenever(transacaoRepository.somarPorMes(TipoTransacao.SAIDA, inicioData, fimData))
            .thenReturn(
                listOf(
                    PontoMensalBruto(2025, 2, BigDecimal("300.00")),
                ),
            )

        val resultado =
            service.execute(ConsultarSerieMensalUseCase.ConsultarSerieMensalCommand(inicio = inicio, fim = fim))

        assertThat(resultado).hasSize(3)
        assertThat(resultado.map { it.mes }).containsExactly(
            YearMonth.of(2025, 1),
            YearMonth.of(2025, 2),
            YearMonth.of(2025, 3),
        )
        assertThat(resultado.map { it.totalReceitas }).containsExactly(
            BigDecimal("1000.00"),
            BigDecimal.ZERO,
            BigDecimal("500.00"),
        )
        assertThat(resultado.map { it.totalDespesas }).containsExactly(
            BigDecimal.ZERO,
            BigDecimal("300.00"),
            BigDecimal.ZERO,
        )
    }

    @Test
    @DisplayName("Lança ValidacaoException quando início é posterior ao fim")
    fun `deve lancar excecao quando inicio posterior ao fim`() {
        assertThatThrownBy {
            service.execute(
                ConsultarSerieMensalUseCase.ConsultarSerieMensalCommand(
                    inicio = YearMonth.of(2025, 6),
                    fim = YearMonth.of(2025, 1),
                ),
            )
        }.isInstanceOf(ValidacaoException::class.java)
    }

    @Test
    @DisplayName("Lança ValidacaoException quando o intervalo em meses excede o máximo permitido")
    fun `deve lancar excecao quando intervalo em meses excede o maximo`() {
        assertThatThrownBy {
            service.execute(
                ConsultarSerieMensalUseCase.ConsultarSerieMensalCommand(
                    inicio = YearMonth.of(2010, 1),
                    fim = YearMonth.of(2025, 12),
                ),
            )
        }.isInstanceOf(ValidacaoException::class.java)
    }
}
