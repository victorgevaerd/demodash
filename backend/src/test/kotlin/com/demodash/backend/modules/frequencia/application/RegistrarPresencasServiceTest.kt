package com.demodash.backend.modules.frequencia.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.frequencia.application.impl.RegistrarPresencasService
import com.demodash.backend.modules.frequencia.application.port.RegistrarPresencasUseCase
import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.domain.port.RegistroPresencaRepository
import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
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
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("RegistrarPresencasService")
class RegistrarPresencasServiceTest {
    @Mock private lateinit var registroPresencaRepository: RegistroPresencaRepository

    @Mock private lateinit var eventoRepository: EventoRepository

    @Mock private lateinit var membroRepository: MembroRepository

    private val fixedClock = Clock.fixed(Instant.parse("2026-06-05T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: RegistrarPresencasUseCase

    @BeforeEach
    fun setup() {
        service = RegistrarPresencasService(registroPresencaRepository, eventoRepository, membroRepository, fixedClock)
    }

    private fun membroFake(id: UUID) =
        Membro(
            id = id,
            email = "membro@test.com",
            nome = "Membro Teste",
            idDeMolay = "12345",
            dataNascimento = LocalDate.of(2000, 1, 1),
            dataIniciacao = LocalDate.of(2014, 1, 1),
            dataElevacao = null,
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
        )

    private val eventoId = UUID.randomUUID()
    private val registradoPorId = UUID.randomUUID()

    private fun eventoFake() =
        Evento.create(
            titulo = "Sessão",
            descricao = null,
            tipo = TipoEvento.SESSAO,
            dataInicio = Instant.parse("2026-06-20T19:00:00Z"),
            dataFim = null,
            diaInteiro = false,
            local = null,
            gestaoId = null,
            criadoPorId = registradoPorId,
            participantesIds = emptySet(),
            criadoPorMembroId = null,
            clock = fixedClock,
        )

    @Nested
    @DisplayName("Sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve salvar novos registros quando não existem registros prévios")
        fun `deve salvar novos registros quando nao existem registros previos`() {
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoFake())
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(emptyList())
            whenever(registroPresencaRepository.salvarTodos(any())).thenAnswer { it.arguments[0] }

            val membroId = UUID.randomUUID()
            whenever(membroRepository.findById(membroId)).thenReturn(membroFake(membroId))
            val command =
                RegistrarPresencasUseCase.RegistrarPresencasCommand(
                    eventoId = eventoId,
                    registradoPorId = registradoPorId,
                    presencas = listOf(RegistrarPresencasUseCase.ItemPresenca(membroId, true)),
                )

            service.execute(command)

            val captor = argumentCaptor<List<RegistroPresenca>>()
            verify(registroPresencaRepository).salvarTodos(captor.capture())
            assertThat(captor.firstValue).hasSize(1)
            assertThat(captor.firstValue.first().membroId).isEqualTo(membroId)
            assertThat(captor.firstValue.first().presente).isTrue()
        }

        @Test
        @DisplayName("Deve atualizar registro existente com novo valor de presença (upsert)")
        fun `deve atualizar registro existente com novo valor de presenca`() {
            val membroId = UUID.randomUUID()
            val registroExistente =
                RegistroPresenca.create(
                    eventoId = eventoId,
                    membroId = membroId,
                    presente = false,
                    registradoPorId = registradoPorId,
                    clock = fixedClock,
                )

            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoFake())
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(listOf(registroExistente))
            whenever(registroPresencaRepository.salvarTodos(any())).thenAnswer { it.arguments[0] }

            val command =
                RegistrarPresencasUseCase.RegistrarPresencasCommand(
                    eventoId = eventoId,
                    registradoPorId = registradoPorId,
                    presencas = listOf(RegistrarPresencasUseCase.ItemPresenca(membroId, true)),
                )

            service.execute(command)

            val captor = argumentCaptor<List<RegistroPresenca>>()
            verify(registroPresencaRepository).salvarTodos(captor.capture())
            // Id preservado (é o mesmo registro)
            assertThat(captor.firstValue.first().id).isEqualTo(registroExistente.id)
            // Presença atualizada
            assertThat(captor.firstValue.first().presente).isTrue()
        }
    }

    @Nested
    @DisplayName("Validação")
    inner class Validacao {
        @Test
        @DisplayName("Deve lançar ResourceNotFoundException quando evento não existe")
        fun `deve lancar ResourceNotFoundException quando evento nao existe`() {
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(null)

            val command =
                RegistrarPresencasUseCase.RegistrarPresencasCommand(
                    eventoId = eventoId,
                    registradoPorId = registradoPorId,
                    presencas = listOf(RegistrarPresencasUseCase.ItemPresenca(UUID.randomUUID(), true)),
                )

            assertThrows<ResourceNotFoundException> { service.execute(command) }
        }

        @Test
        @DisplayName("Deve lançar ResourceNotFoundException quando membroId não existe na base")
        fun `deve lancar ResourceNotFoundException quando membroId nao existe`() {
            val membroIdInvalido = UUID.randomUUID()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoFake())
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(emptyList())
            whenever(membroRepository.findById(membroIdInvalido)).thenReturn(null)

            val command =
                RegistrarPresencasUseCase.RegistrarPresencasCommand(
                    eventoId = eventoId,
                    registradoPorId = registradoPorId,
                    presencas = listOf(RegistrarPresencasUseCase.ItemPresenca(membroIdInvalido, true)),
                )

            assertThrows<ResourceNotFoundException> { service.execute(command) }
        }
    }
}
