package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.modules.gestaofinanceira.application.impl.RegistrarTransacaoService
import com.demodash.backend.modules.gestaofinanceira.application.impl.TipoTransacaoNaoAutorizadoException
import com.demodash.backend.modules.gestaofinanceira.application.port.RegistrarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("RegistrarTransacaoService")
class RegistrarTransacaoServiceTest {
    @Mock
    private lateinit var transacaoRepository: TransacaoRepository

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T10:00:00Z"), ZoneOffset.UTC)
    private lateinit var service: RegistrarTransacaoService

    private val registradoPorId = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        service = RegistrarTransacaoService(transacaoRepository, fixedClock)
    }

    private fun buildCommand(
        tipo: TipoTransacao,
        authorities: Collection<String>,
        valor: BigDecimal = BigDecimal("100.00"),
        superuser: Boolean = false,
    ) = RegistrarTransacaoUseCase.RegistrarTransacaoCommand(
        tipo = tipo,
        categoria = CategoriaTransacao.MENSALIDADE,
        valor = valor,
        descricao = "Mensalidade de junho",
        data = LocalDate.of(2025, 6, 1),
        comprovanteUrl = null,
        gestaoId = null,
        registradoPorId = registradoPorId,
        callerAuthorities = authorities,
        callerSuperuser = superuser,
    )

    @Nested
    @DisplayName("Cenários de sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve registrar ENTRADA quando caller tem FINANCEIRO:REGISTRAR_ENTRADA")
        fun `deve registrar entrada com permissao correta`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.ENTRADA,
                    authorities = listOf(Permissao.FINANCEIRO_REGISTRAR_ENTRADA.codigo),
                )
            val transacaoSalva =
                Transacao.create(
                    tipo = command.tipo,
                    categoria = command.categoria,
                    valor = command.valor,
                    descricao = command.descricao,
                    data = command.data,
                    comprovanteUrl = null,
                    gestaoId = null,
                    registradoPorId = registradoPorId,
                    clock = fixedClock,
                )
            whenever(transacaoRepository.salvar(any())).thenReturn(transacaoSalva)

            val result = service.execute(command)

            assertThat(result.tipo).isEqualTo(TipoTransacao.ENTRADA)
            assertThat(result.valor).isEqualByComparingTo(BigDecimal("100.00"))
        }

        @Test
        @DisplayName("Deve registrar SAIDA quando caller tem FINANCEIRO:REGISTRAR_SAIDA")
        fun `deve registrar saida com permissao correta`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.SAIDA,
                    authorities = listOf(Permissao.FINANCEIRO_REGISTRAR_SAIDA.codigo),
                )
            val transacaoSalva =
                Transacao.create(
                    tipo = command.tipo,
                    categoria = command.categoria,
                    valor = command.valor,
                    descricao = command.descricao,
                    data = command.data,
                    comprovanteUrl = null,
                    gestaoId = null,
                    registradoPorId = registradoPorId,
                    clock = fixedClock,
                )
            whenever(transacaoRepository.salvar(any())).thenReturn(transacaoSalva)

            val result = service.execute(command)

            assertThat(result.tipo).isEqualTo(TipoTransacao.SAIDA)
        }

        @Test
        @DisplayName("Deve registrar transação para superuser mesmo sem a permissão financeira específica")
        fun `deve registrar transacao quando caller e superuser sem permissao especifica`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.ENTRADA,
                    authorities = emptyList(),
                    superuser = true,
                )
            val transacaoSalva =
                Transacao.create(
                    tipo = command.tipo,
                    categoria = command.categoria,
                    valor = command.valor,
                    descricao = command.descricao,
                    data = command.data,
                    comprovanteUrl = null,
                    gestaoId = null,
                    registradoPorId = registradoPorId,
                    clock = fixedClock,
                )
            whenever(transacaoRepository.salvar(any())).thenReturn(transacaoSalva)

            val result = service.execute(command)

            assertThat(result.tipo).isEqualTo(TipoTransacao.ENTRADA)
        }
    }

    @Nested
    @DisplayName("Cenários de erro")
    inner class Erro {
        @Test
        @DisplayName("Deve lançar TipoTransacaoNaoAutorizadoException ao registrar SAIDA sem permissão")
        fun `deve lancar excecao ao registrar SAIDA sem permissao`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.SAIDA,
                    authorities = listOf(Permissao.FINANCEIRO_REGISTRAR_ENTRADA.codigo),
                )

            val ex = assertThrows<TipoTransacaoNaoAutorizadoException> { service.execute(command) }

            assertThat(ex.errorCode).isEqualTo("TIPO_TRANSACAO_NAO_AUTORIZADO")
        }

        @Test
        @DisplayName("Deve lançar TipoTransacaoNaoAutorizadoException ao registrar ENTRADA sem permissão")
        fun `deve lancar excecao ao registrar ENTRADA sem permissao`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.ENTRADA,
                    authorities = listOf(Permissao.FINANCEIRO_REGISTRAR_SAIDA.codigo),
                )

            assertThrows<TipoTransacaoNaoAutorizadoException> { service.execute(command) }
        }

        @Test
        @DisplayName(
            "Deve lançar TipoTransacaoNaoAutorizadoException quando caller não tem nenhuma permissão financeira",
        )
        fun `deve lancar excecao quando caller nao tem permissao financeira`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.ENTRADA,
                    authorities = emptyList(),
                )

            assertThrows<TipoTransacaoNaoAutorizadoException> { service.execute(command) }
        }
    }
}
