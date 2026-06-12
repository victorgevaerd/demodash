package com.demodash.backend.modules.frequencia.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.frequencia.application.impl.ConsultarChamadaEventoService
import com.demodash.backend.modules.frequencia.application.port.ConsultarChamadaEventoUseCase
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
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("ConsultarChamadaEventoService")
class ConsultarChamadaEventoServiceTest {
    @Mock private lateinit var registroPresencaRepository: RegistroPresencaRepository

    @Mock private lateinit var eventoRepository: EventoRepository

    @Mock private lateinit var membroRepository: MembroRepository

    private val fixedClock = Clock.fixed(Instant.parse("2026-06-05T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: ConsultarChamadaEventoUseCase

    private val eventoId = UUID.randomUUID()
    private val participanteId = UUID.randomUUID()
    private val naoParticipanteId = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        service = ConsultarChamadaEventoService(registroPresencaRepository, eventoRepository, membroRepository)
    }

    private fun eventoFake(participantesIds: Set<UUID> = setOf(participanteId)) =
        Evento
            .create(
                titulo = "Sessão",
                descricao = null,
                tipo = TipoEvento.SESSAO,
                dataInicio = Instant.parse("2026-06-20T19:00:00Z"),
                dataFim = null,
                diaInteiro = false,
                local = null,
                gestaoId = null,
                criadoPorId = UUID.randomUUID(),
                participantesIds = participantesIds,
                criadoPorMembroId = null,
                clock = fixedClock,
            ).copy(id = eventoId)

    private fun membroFake(
        id: UUID,
        nome: String = "Membro $id",
    ) = Membro(
        id = id,
        email = "$id@test.com",
        nome = nome,
        idDeMolay = id.toString().take(5),
        dataNascimento = LocalDate.of(2000, 1, 1),
        dataIniciacao = LocalDate.of(2015, 1, 1),
        dataElevacao = null,
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
    )

    @Nested
    @DisplayName("Sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve retornar apenas os participantes do evento, excluindo não-participantes")
        fun `deve retornar apenas participantes do evento`() {
            val evento = eventoFake(participantesIds = setOf(participanteId))
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(evento)
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(emptyList())
            whenever(membroRepository.findAllByIds(setOf(participanteId)))
                .thenReturn(listOf(membroFake(participanteId, "Participante")))

            val resultado = service.execute(eventoId)

            assertThat(resultado).hasSize(1)
            assertThat(resultado.map { it.membroId }).containsExactly(participanteId)
            assertThat(resultado.map { it.membroId }).doesNotContain(naoParticipanteId)
        }

        @Test
        @DisplayName("Deve retornar presente=null para membro sem registro de presença")
        fun `deve retornar presente null quando sem registro`() {
            val evento = eventoFake()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(evento)
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(emptyList())
            whenever(membroRepository.findAllByIds(setOf(participanteId)))
                .thenReturn(listOf(membroFake(participanteId)))

            val resultado = service.execute(eventoId)

            assertThat(resultado).hasSize(1)
            assertThat(resultado.first().presente).isNull()
        }

        @Test
        @DisplayName("Deve retornar presente=true quando membro tem registro de presença")
        fun `deve retornar presente true quando ha registro`() {
            val evento = eventoFake()
            val registro =
                RegistroPresenca(
                    id = UUID.randomUUID(),
                    eventoId = eventoId,
                    membroId = participanteId,
                    presente = true,
                    registradoPorId = UUID.randomUUID(),
                    createdAt = Instant.parse("2026-06-20T20:00:00Z"),
                    updatedAt = Instant.parse("2026-06-20T20:00:00Z"),
                )
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(evento)
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(listOf(registro))
            whenever(membroRepository.findAllByIds(setOf(participanteId)))
                .thenReturn(listOf(membroFake(participanteId)))

            val resultado = service.execute(eventoId)

            assertThat(resultado.first().presente).isTrue()
        }

        @Test
        @DisplayName("Deve retornar lista vazia para evento sem participantes")
        fun `deve retornar lista vazia para evento sem participantes`() {
            val evento = eventoFake(participantesIds = emptySet())
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(evento)
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(emptyList())
            whenever(membroRepository.findAllByIds(emptySet())).thenReturn(emptyList())

            val resultado = service.execute(eventoId)

            assertThat(resultado).isEmpty()
        }

        @Test
        @DisplayName("Deve retornar resultados ordenados por nome")
        fun `deve retornar resultados ordenados por nome`() {
            val idA = UUID.randomUUID()
            val idB = UUID.randomUUID()
            val evento = eventoFake(participantesIds = setOf(idA, idB))
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(evento)
            whenever(registroPresencaRepository.buscarPorEvento(eventoId)).thenReturn(emptyList())
            whenever(membroRepository.findAllByIds(setOf(idA, idB)))
                .thenReturn(listOf(membroFake(idA, "Zé"), membroFake(idB, "Ana")))

            val resultado = service.execute(eventoId)

            assertThat(resultado.map { it.membroNome }).containsExactly("Ana", "Zé")
        }
    }

    @Nested
    @DisplayName("Erros")
    inner class Erros {
        @Test
        @DisplayName("Deve lançar ResourceNotFoundException quando evento não existe")
        fun `deve lancar ResourceNotFoundException quando evento nao existe`() {
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(null)

            assertThrows<ResourceNotFoundException> { service.execute(eventoId) }
        }
    }
}
