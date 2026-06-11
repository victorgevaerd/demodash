package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.modules.gestaofinanceira.application.impl.ConsultarResumoFinanceiroService
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarResumoFinanceiroUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.eq
import org.mockito.kotlin.isNull
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@ExtendWith(MockitoExtension::class)
@DisplayName("ConsultarResumoFinanceiroService")
class ConsultarResumoFinanceiroServiceTest {
    @Mock
    private lateinit var transacaoRepository: TransacaoRepository

    private lateinit var service: ConsultarResumoFinanceiroService

    @BeforeEach
    fun setup() {
        service = ConsultarResumoFinanceiroService(transacaoRepository)
    }

    @Test
    @DisplayName("Saldo acumulado considera entradas e saídas até o fim do mês; totais restritos ao mês")
    fun `deve calcular saldo acumulado e totais do mes`() {
        val mes = YearMonth.of(2025, 6)
        val inicio = LocalDate.of(2025, 6, 1)
        val fim = LocalDate.of(2025, 6, 30)

        whenever(transacaoRepository.somar(eq(TipoTransacao.ENTRADA), isNull(), eq(fim)))
            .thenReturn(BigDecimal("1000.00"))
        whenever(transacaoRepository.somar(eq(TipoTransacao.SAIDA), isNull(), eq(fim)))
            .thenReturn(BigDecimal("400.00"))
        whenever(transacaoRepository.somar(TipoTransacao.ENTRADA, inicio, fim))
            .thenReturn(BigDecimal("300.00"))
        whenever(transacaoRepository.somar(TipoTransacao.SAIDA, inicio, fim))
            .thenReturn(BigDecimal("100.00"))

        val resultado =
            service.execute(ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand(mes = mes))

        assertThat(resultado.saldoAcumulado).isEqualByComparingTo(BigDecimal("600.00"))
        assertThat(resultado.totalReceitas).isEqualByComparingTo(BigDecimal("300.00"))
        assertThat(resultado.totalDespesas).isEqualByComparingTo(BigDecimal("100.00"))
    }
}
