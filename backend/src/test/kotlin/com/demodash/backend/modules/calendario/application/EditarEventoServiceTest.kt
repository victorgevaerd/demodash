package com.demodash.backend.modules.calendario.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.calendario.application.impl.EditarEventoService
import com.demodash.backend.modules.calendario.application.port.EditarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("EditarEventoService")
class EditarEventoServiceTest {
    @Mock private lateinit var eventoRepository: EventoRepository

    private val fixedClock = Clock.fixed(Instant.parse("2026-06-05T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: EditarEventoUseCase

    private val dataInicio = Instant.parse("2026-06-20T19:00:00Z")
    private val eventoId = UUID.randomUUID()
    private val criadorId = UUID.randomUUID()

    private val eventoExistente =
        Evento
            .create(
                titulo = "Sessão Ordinária",
                descricao = "Descrição original",
                tipo = TipoEvento.SESSAO,
                dataInicio = dataInicio,
                dataFim = null,
                diaInteiro = false,
                local = "Salão do Capítulo",
                gestaoId = null,
                criadoPorId = criadorId,
                clock = fixedClock,
            ).copy(id = eventoId)

    @BeforeEach
    fun setup() {
        service = EditarEventoService(eventoRepository, fixedClock)
    }

    @Nested
    @DisplayName("Edição com sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve editar apenas o título preservando os demais campos")
        fun `deve editar apenas o titulo preservando os demais campos`() {
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val command =
                EditarEventoUseCase.EditarEventoCommand(
                    id = eventoId,
                    titulo = "Sessão Ordinária Atualizada",
                    descricao = null,
                    tipo = null,
                    dataInicio = null,
                    dataFim = null,
                    diaInteiro = null,
                    local = null,
                )

            val result = service.execute(command)

            assertThat(result.titulo).isEqualTo("Sessão Ordinária Atualizada")
            assertThat(result.descricao).isEqualTo("Descrição original")
            assertThat(result.tipo).isEqualTo(TipoEvento.SESSAO)
            assertThat(result.dataInicio).isEqualTo(dataInicio)
            verify(eventoRepository).atualizar(any())
        }

        @Test
        @DisplayName("Deve atualizar data de início e término com valores válidos")
        fun `deve atualizar datas com valores validos`() {
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val novaDataInicio = Instant.parse("2026-07-10T19:00:00Z")
            val novaDataFim = Instant.parse("2026-07-10T22:00:00Z")

            val command =
                EditarEventoUseCase.EditarEventoCommand(
                    id = eventoId,
                    titulo = null,
                    descricao = null,
                    tipo = null,
                    dataInicio = novaDataInicio,
                    dataFim = novaDataFim,
                    diaInteiro = null,
                    local = null,
                )

            val result = service.execute(command)

            assertThat(result.dataInicio).isEqualTo(novaDataInicio)
            assertThat(result.dataFim).isEqualTo(novaDataFim)
        }
    }

    @Nested
    @DisplayName("Erros")
    inner class Erros {
        @Test
        @DisplayName("Deve lançar ResourceNotFoundException para evento inexistente")
        fun `deve lancar ResourceNotFoundException para evento inexistente`() {
            val idInexistente = UUID.randomUUID()
            whenever(eventoRepository.buscarPorId(idInexistente)).thenReturn(null)

            val command =
                EditarEventoUseCase.EditarEventoCommand(
                    id = idInexistente,
                    titulo = "Novo título",
                    descricao = null,
                    tipo = null,
                    dataInicio = null,
                    dataFim = null,
                    diaInteiro = null,
                    local = null,
                )

            assertThrows<ResourceNotFoundException> { service.execute(command) }
        }

        @Test
        @DisplayName("Deve lançar ValidacaoException quando dataFim resultante é anterior à dataInicio")
        fun `deve lancar ValidacaoException quando dataFim resultante e anterior a dataInicio`() {
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)

            val dataFimInvalida = dataInicio.minusSeconds(3600) // 1 hora antes do início

            val command =
                EditarEventoUseCase.EditarEventoCommand(
                    id = eventoId,
                    titulo = null,
                    descricao = null,
                    tipo = null,
                    dataInicio = null,
                    dataFim = dataFimInvalida,
                    diaInteiro = null,
                    local = null,
                )

            assertThrows<ValidacaoException> { service.execute(command) }
        }
    }
}
