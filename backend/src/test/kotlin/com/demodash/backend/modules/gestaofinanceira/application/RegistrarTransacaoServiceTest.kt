package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.modules.gestaofinanceira.application.impl.RegistrarTransacaoService
import com.demodash.backend.modules.gestaofinanceira.application.impl.TipoTransacaoNaoAutorizadoException
import com.demodash.backend.modules.gestaofinanceira.application.port.RegistrarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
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

    @Mock
    private lateinit var categoriaFinanceiraRepository: CategoriaFinanceiraRepository

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T10:00:00Z"), ZoneOffset.UTC)
    private lateinit var service: RegistrarTransacaoService

    private val registradoPorId = UUID.randomUUID()
    private val categoriaEntradaId = UUID.randomUUID()
    private val categoriaSaidaId = UUID.randomUUID()

    private val categoriaEntrada =
        CategoriaFinanceira(
            id = categoriaEntradaId,
            nome = "Mensalidade",
            tipo = TipoTransacao.ENTRADA,
            descricao = null,
            createdAt = Instant.now(fixedClock),
            updatedAt = Instant.now(fixedClock),
        )

    private val categoriaSaida =
        CategoriaFinanceira(
            id = categoriaSaidaId,
            nome = "Material",
            tipo = TipoTransacao.SAIDA,
            descricao = null,
            createdAt = Instant.now(fixedClock),
            updatedAt = Instant.now(fixedClock),
        )

    @BeforeEach
    fun setup() {
        service = RegistrarTransacaoService(transacaoRepository, categoriaFinanceiraRepository, fixedClock)
    }

    private fun buildCommand(
        tipo: TipoTransacao,
        authorities: Collection<String>,
        valor: BigDecimal = BigDecimal("100.00"),
        superuser: Boolean = false,
        categoriaId: UUID = if (tipo == TipoTransacao.ENTRADA) categoriaEntradaId else categoriaSaidaId,
    ) = RegistrarTransacaoUseCase.RegistrarTransacaoCommand(
        tipo = tipo,
        categoriaId = categoriaId,
        valor = valor,
        descricao = "Mensalidade de junho",
        data = LocalDate.of(2025, 6, 1),
        comprovanteUrl = null,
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
            whenever(categoriaFinanceiraRepository.findById(categoriaEntradaId)).thenReturn(categoriaEntrada)
            val transacaoSalva =
                Transacao.create(
                    tipo = command.tipo,
                    categoria = categoriaEntrada,
                    valor = command.valor,
                    descricao = command.descricao,
                    data = command.data,
                    comprovanteUrl = null,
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
            whenever(categoriaFinanceiraRepository.findById(categoriaSaidaId)).thenReturn(categoriaSaida)
            val transacaoSalva =
                Transacao.create(
                    tipo = command.tipo,
                    categoria = categoriaSaida,
                    valor = command.valor,
                    descricao = command.descricao,
                    data = command.data,
                    comprovanteUrl = null,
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
            whenever(categoriaFinanceiraRepository.findById(categoriaEntradaId)).thenReturn(categoriaEntrada)
            val transacaoSalva =
                Transacao.create(
                    tipo = command.tipo,
                    categoria = categoriaEntrada,
                    valor = command.valor,
                    descricao = command.descricao,
                    data = command.data,
                    comprovanteUrl = null,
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

        @Test
        @DisplayName("Deve lançar ResourceNotFoundException quando categoria não existe")
        fun `deve lancar excecao quando categoria nao existe`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.ENTRADA,
                    authorities = listOf(Permissao.FINANCEIRO_REGISTRAR_ENTRADA.codigo),
                )
            whenever(categoriaFinanceiraRepository.findById(categoriaEntradaId)).thenReturn(null)

            assertThrows<ResourceNotFoundException> { service.execute(command) }
        }

        @Test
        @DisplayName("Deve lançar ValidacaoException quando o tipo da categoria não corresponde ao tipo da transação")
        fun `deve lancar excecao quando tipo da categoria diverge do tipo da transacao`() {
            val command =
                buildCommand(
                    tipo = TipoTransacao.ENTRADA,
                    authorities = listOf(Permissao.FINANCEIRO_REGISTRAR_ENTRADA.codigo),
                    categoriaId = categoriaSaidaId,
                )
            whenever(categoriaFinanceiraRepository.findById(categoriaSaidaId)).thenReturn(categoriaSaida)

            val ex = assertThrows<ValidacaoException> { service.execute(command) }

            assertThat(ex.errorCode).isEqualTo("VALIDACAO")
        }
    }
}
