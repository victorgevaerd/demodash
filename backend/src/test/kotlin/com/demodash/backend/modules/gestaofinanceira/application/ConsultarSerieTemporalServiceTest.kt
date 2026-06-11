package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.gestaofinanceira.application.impl.ConsultarSerieTemporalService
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieTemporalUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Granularidade
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoMensalBruto
import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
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
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate

@ExtendWith(MockitoExtension::class)
@DisplayName("ConsultarSerieTemporalService")
class ConsultarSerieTemporalServiceTest {
    @Mock
    private lateinit var transacaoRepository: TransacaoRepository

    private lateinit var service: ConsultarSerieTemporalService

    @BeforeEach
    fun setup() {
        service = ConsultarSerieTemporalService(transacaoRepository)
    }

    @Test
    @DisplayName("Granularidade DIA preenche com zero os dias sem transação, mantendo a ordem")
    fun `deve preencher dias sem transacao com zero`() {
        val inicio = LocalDate.of(2025, 6, 1)
        val fim = LocalDate.of(2025, 6, 5)
        whenever(transacaoRepository.somarPorDia(TipoTransacao.ENTRADA, inicio, fim))
            .thenReturn(
                listOf(
                    PontoSerie(LocalDate.of(2025, 6, 1), BigDecimal("100.00")),
                    PontoSerie(LocalDate.of(2025, 6, 4), BigDecimal("50.00")),
                ),
            )

        val resultado =
            service.execute(
                ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                    tipo = TipoTransacao.ENTRADA,
                    granularidade = Granularidade.DIA,
                    inicio = inicio,
                    fim = fim,
                ),
            )

        assertThat(resultado).hasSize(5)
        assertThat(resultado.map { it.periodo })
            .containsExactly(
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 2),
                LocalDate.of(2025, 6, 3),
                LocalDate.of(2025, 6, 4),
                LocalDate.of(2025, 6, 5),
            )
        assertThat(resultado.map { it.total })
            .containsExactly(
                BigDecimal("100.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal("50.00"),
                BigDecimal.ZERO,
            )
    }

    @Test
    @DisplayName("Granularidade MES preenche com zero os meses sem transação, mantendo a ordem")
    fun `deve preencher meses sem transacao com zero`() {
        val inicio = LocalDate.of(2025, 1, 1)
        val fim = LocalDate.of(2025, 3, 31)
        whenever(transacaoRepository.somarPorMes(TipoTransacao.SAIDA, inicio, fim))
            .thenReturn(
                listOf(
                    PontoMensalBruto(2025, 1, BigDecimal("200.00")),
                    PontoMensalBruto(2025, 3, BigDecimal("80.00")),
                ),
            )

        val resultado =
            service.execute(
                ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                    tipo = TipoTransacao.SAIDA,
                    granularidade = Granularidade.MES,
                    inicio = inicio,
                    fim = fim,
                ),
            )

        assertThat(resultado).hasSize(3)
        assertThat(resultado.map { it.periodo })
            .containsExactly(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 3, 1),
            )
        assertThat(resultado.map { it.total })
            .containsExactly(BigDecimal("200.00"), BigDecimal.ZERO, BigDecimal("80.00"))
    }

    @Test
    @DisplayName("Granularidade MES soma o mês inteiro mesmo quando início/fim caem no meio do mês")
    fun `deve normalizar bounds para mes inteiro na granularidade MES`() {
        val inicio = LocalDate.of(2025, 1, 15)
        val fim = LocalDate.of(2025, 3, 10)
        whenever(transacaoRepository.somarPorMes(eq(TipoTransacao.SAIDA), any(), any()))
            .thenReturn(emptyList())

        service.execute(
            ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                tipo = TipoTransacao.SAIDA,
                granularidade = Granularidade.MES,
                inicio = inicio,
                fim = fim,
            ),
        )

        verify(transacaoRepository).somarPorMes(
            TipoTransacao.SAIDA,
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2025, 3, 31),
        )
    }

    @Test
    @DisplayName("Lança ValidacaoException quando início é posterior ao fim")
    fun `deve lancar excecao quando inicio posterior ao fim`() {
        assertThatThrownBy {
            service.execute(
                ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                    tipo = TipoTransacao.ENTRADA,
                    granularidade = Granularidade.DIA,
                    inicio = LocalDate.of(2025, 6, 10),
                    fim = LocalDate.of(2025, 6, 1),
                ),
            )
        }.isInstanceOf(ValidacaoException::class.java)
    }

    @Test
    @DisplayName("Lança ValidacaoException quando o intervalo em dias excede o máximo permitido")
    fun `deve lancar excecao quando intervalo em dias excede o maximo`() {
        assertThatThrownBy {
            service.execute(
                ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                    tipo = TipoTransacao.ENTRADA,
                    granularidade = Granularidade.DIA,
                    inicio = LocalDate.of(2024, 1, 1),
                    fim = LocalDate.of(2025, 12, 31),
                ),
            )
        }.isInstanceOf(ValidacaoException::class.java)
    }

    @Test
    @DisplayName("Lança ValidacaoException quando o intervalo em meses excede o máximo permitido")
    fun `deve lancar excecao quando intervalo em meses excede o maximo`() {
        assertThatThrownBy {
            service.execute(
                ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                    tipo = TipoTransacao.ENTRADA,
                    granularidade = Granularidade.MES,
                    inicio = LocalDate.of(2010, 1, 1),
                    fim = LocalDate.of(2025, 12, 31),
                ),
            )
        }.isInstanceOf(ValidacaoException::class.java)
    }
}
