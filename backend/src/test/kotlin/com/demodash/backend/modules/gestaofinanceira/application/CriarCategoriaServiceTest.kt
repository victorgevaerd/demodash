package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.modules.gestaofinanceira.application.impl.CriarCategoriaService
import com.demodash.backend.modules.gestaofinanceira.application.port.CriarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.exception.CategoriaNomeDuplicadoException
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@ExtendWith(MockitoExtension::class)
@DisplayName("CriarCategoriaService")
class CriarCategoriaServiceTest {
    @Mock
    private lateinit var categoriaFinanceiraRepository: CategoriaFinanceiraRepository

    private val fixedClock = Clock.fixed(Instant.parse("2025-06-01T10:00:00Z"), ZoneOffset.UTC)
    private lateinit var service: CriarCategoriaUseCase

    @BeforeEach
    fun setup() {
        service = CriarCategoriaService(categoriaFinanceiraRepository, fixedClock)
    }

    @Test
    @DisplayName("Deve criar categoria com sucesso")
    fun `deve criar categoria com sucesso`() {
        val command =
            CriarCategoriaUseCase.CriarCategoriaCommand(
                nome = "Eventos",
                tipo = TipoTransacao.ENTRADA,
                descricao = "Receitas de eventos",
            )
        whenever(categoriaFinanceiraRepository.existsByNomeIgnoreCaseAndTipo("Eventos", TipoTransacao.ENTRADA))
            .thenReturn(false)
        whenever(categoriaFinanceiraRepository.save(any())).thenAnswer { it.getArgument(0) as CategoriaFinanceira }

        val result = service.execute(command)

        assertThat(result.nome).isEqualTo("Eventos")
        assertThat(result.tipo).isEqualTo(TipoTransacao.ENTRADA)
        assertThat(result.descricao).isEqualTo("Receitas de eventos")
        verify(categoriaFinanceiraRepository).save(argThat { nome == "Eventos" && tipo == TipoTransacao.ENTRADA })
    }

    @Test
    @DisplayName("Deve normalizar espaços do nome antes de salvar")
    fun `deve normalizar espacos do nome`() {
        val command =
            CriarCategoriaUseCase.CriarCategoriaCommand(
                nome = "  Eventos   Especiais  ",
                tipo = TipoTransacao.ENTRADA,
                descricao = null,
            )
        whenever(
            categoriaFinanceiraRepository.existsByNomeIgnoreCaseAndTipo("Eventos Especiais", TipoTransacao.ENTRADA),
        ).thenReturn(false)
        whenever(categoriaFinanceiraRepository.save(any())).thenAnswer { it.getArgument(0) as CategoriaFinanceira }

        val result = service.execute(command)

        assertThat(result.nome).isEqualTo("Eventos Especiais")
    }

    @Test
    @DisplayName("Deve lançar CategoriaNomeDuplicadoException quando nome já existe para o tipo")
    fun `deve lancar excecao quando nome ja existe para o tipo`() {
        val command =
            CriarCategoriaUseCase.CriarCategoriaCommand(
                nome = "Material",
                tipo = TipoTransacao.SAIDA,
                descricao = null,
            )
        whenever(categoriaFinanceiraRepository.existsByNomeIgnoreCaseAndTipo("Material", TipoTransacao.SAIDA))
            .thenReturn(true)

        assertThrows<CategoriaNomeDuplicadoException> { service.execute(command) }

        verify(categoriaFinanceiraRepository, never()).save(any())
    }
}
