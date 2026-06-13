package com.demodash.backend.modules.gestaofinanceira.application

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.gestaofinanceira.application.impl.DeletarCategoriaService
import com.demodash.backend.modules.gestaofinanceira.application.port.DeletarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.dao.DataIntegrityViolationException
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("DeletarCategoriaService")
class DeletarCategoriaServiceTest {
    @Mock
    private lateinit var categoriaFinanceiraRepository: CategoriaFinanceiraRepository

    private lateinit var service: DeletarCategoriaUseCase

    private val categoriaId = UUID.randomUUID()

    private val categoriaExistente =
        CategoriaFinanceira(
            id = categoriaId,
            nome = "Material",
            tipo = TipoTransacao.SAIDA,
            descricao = null,
            createdAt = Instant.parse("2025-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
        )

    @BeforeEach
    fun setup() {
        service = DeletarCategoriaService(categoriaFinanceiraRepository)
    }

    @Test
    @DisplayName("Deve deletar categoria com sucesso")
    fun `deve deletar categoria com sucesso`() {
        whenever(categoriaFinanceiraRepository.findById(categoriaId)).thenReturn(categoriaExistente)
        whenever(categoriaFinanceiraRepository.existsTransacoesVinculadas(categoriaId)).thenReturn(false)

        service.execute(categoriaId)

        verify(categoriaFinanceiraRepository).deleteById(categoriaId)
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando categoria não existe")
    fun `deve lancar excecao quando categoria nao existe`() {
        whenever(categoriaFinanceiraRepository.findById(categoriaId)).thenReturn(null)

        assertThrows<ResourceNotFoundException> { service.execute(categoriaId) }

        verify(categoriaFinanceiraRepository, never()).deleteById(any())
    }

    @Test
    @DisplayName("Deve lançar ConflictException quando categoria está vinculada a transações")
    fun `deve lancar excecao quando categoria esta em uso`() {
        whenever(categoriaFinanceiraRepository.findById(categoriaId)).thenReturn(categoriaExistente)
        whenever(categoriaFinanceiraRepository.existsTransacoesVinculadas(categoriaId)).thenReturn(true)

        assertThrows<ConflictException> { service.execute(categoriaId) }

        verify(categoriaFinanceiraRepository, never()).deleteById(any())
    }

    @Test
    @DisplayName(
        "Deve lançar ConflictException quando o delete viola FK por uma transação " +
            "vinculada após o pré-check (corrida)",
    )
    fun `deve lancar excecao quando delete viola fk apos pre-check`() {
        whenever(categoriaFinanceiraRepository.findById(categoriaId)).thenReturn(categoriaExistente)
        whenever(categoriaFinanceiraRepository.existsTransacoesVinculadas(categoriaId)).thenReturn(false)
        whenever(categoriaFinanceiraRepository.deleteById(categoriaId))
            .thenThrow(DataIntegrityViolationException("FK_TRANSACAO_CATEGORIA"))

        assertThrows<ConflictException> { service.execute(categoriaId) }
    }
}
