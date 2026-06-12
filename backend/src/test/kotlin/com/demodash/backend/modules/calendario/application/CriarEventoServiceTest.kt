package com.demodash.backend.modules.calendario.application

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.calendario.application.impl.CriarEventoService
import com.demodash.backend.modules.calendario.application.port.CriarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("CriarEventoService")
class CriarEventoServiceTest {
    @Mock private lateinit var eventoRepository: EventoRepository

    @Mock private lateinit var membroRepository: MembroRepository

    private val fixedClock = Clock.fixed(Instant.parse("2026-06-05T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: CriarEventoUseCase

    @BeforeEach
    fun setup() {
        service = CriarEventoService(eventoRepository, membroRepository, fixedClock)
    }

    private fun command(
        dataInicio: Instant = Instant.parse("2026-06-20T19:00:00Z"),
        dataFim: Instant? = null,
        participantesIds: Set<UUID> = emptySet(),
        criadoPorMembroId: UUID? = null,
    ) = CriarEventoUseCase.CriarEventoCommand(
        titulo = "Sessão Ordinária",
        descricao = null,
        tipo = TipoEvento.SESSAO,
        dataInicio = dataInicio,
        dataFim = dataFim,
        diaInteiro = false,
        local = "Salão do Capítulo",
        gestaoId = null,
        criadoPorId = UUID.randomUUID(),
        participantesIds = participantesIds,
        criadoPorMembroId = criadoPorMembroId,
    )

    @Nested
    @DisplayName("Criação com sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve criar evento sem data de término")
        fun `deve criar evento sem data de termino`() {
            val evento = buildEvento(dataFim = null)
            whenever(eventoRepository.salvar(any())).thenReturn(evento)

            val result = service.execute(command())

            assertThat(result.titulo).isEqualTo("Sessão Ordinária")
            assertThat(result.dataFim).isNull()
            verify(eventoRepository).salvar(any())
        }

        @Test
        @DisplayName("Deve criar evento com data de término igual à de início")
        fun `deve criar evento com data fim igual a inicio`() {
            val dataInicio = Instant.parse("2026-06-20T19:00:00Z")
            val evento = buildEvento(dataFim = dataInicio)
            whenever(eventoRepository.salvar(any())).thenReturn(evento)

            val result = service.execute(command(dataInicio = dataInicio, dataFim = dataInicio))

            assertThat(result.dataFim).isEqualTo(dataInicio)
        }

        @Test
        @DisplayName("Deve criar evento com data de término posterior à de início")
        fun `deve criar evento com data fim posterior a inicio`() {
            val dataInicio = Instant.parse("2026-06-20T19:00:00Z")
            val dataFim = Instant.parse("2026-06-20T22:00:00Z")
            val evento = buildEvento(dataFim = dataFim)
            whenever(eventoRepository.salvar(any())).thenReturn(evento)

            val result = service.execute(command(dataInicio = dataInicio, dataFim = dataFim))

            assertThat(result.dataFim).isEqualTo(dataFim)
        }

        @Test
        @DisplayName("Deve incluir o criador como participante mesmo se não enviado no payload")
        fun `deve incluir o criador como participante`() {
            val membroId = UUID.randomUUID()
            val evento = buildEvento(participantesIds = setOf(membroId))
            whenever(eventoRepository.salvar(any())).thenReturn(evento)

            val result = service.execute(command(criadoPorMembroId = membroId))

            assertThat(result.participantesIds).contains(membroId)
        }

        @Test
        @DisplayName("Deve validar e aceitar participantes existentes")
        fun `deve aceitar participantes existentes`() {
            val membroId = UUID.randomUUID()
            val membro = buildMembro(membroId)
            whenever(membroRepository.findAllByIds(setOf(membroId))).thenReturn(listOf(membro))
            val evento = buildEvento(participantesIds = setOf(membroId))
            whenever(eventoRepository.salvar(any())).thenReturn(evento)

            val result = service.execute(command(participantesIds = setOf(membroId)))

            assertThat(result.participantesIds).contains(membroId)
        }
    }

    @Nested
    @DisplayName("Validação de domínio")
    inner class Validacao {
        @Test
        @DisplayName("Deve lançar ValidacaoException quando data de término é anterior à de início")
        fun `deve lancar ValidacaoException quando dataFim e anterior a dataInicio`() {
            val dataInicio = Instant.parse("2026-06-20T19:00:00Z")
            val dataFim = Instant.parse("2026-06-20T18:00:00Z") // antes do início

            assertThrows<ValidacaoException> {
                service.execute(command(dataInicio = dataInicio, dataFim = dataFim))
            }
        }

        @Test
        @DisplayName("Deve lançar ValidacaoException quando participante não existe")
        fun `deve lancar ValidacaoException quando participante nao existe`() {
            val idInexistente = UUID.randomUUID()
            whenever(membroRepository.findAllByIds(setOf(idInexistente))).thenReturn(emptyList())

            assertThrows<ValidacaoException> {
                service.execute(command(participantesIds = setOf(idInexistente)))
            }
        }
    }

    private fun buildEvento(
        dataFim: Instant? = null,
        participantesIds: Set<UUID> = emptySet(),
    ): Evento =
        Evento.create(
            titulo = "Sessão Ordinária",
            descricao = null,
            tipo = TipoEvento.SESSAO,
            dataInicio = Instant.parse("2026-06-20T19:00:00Z"),
            dataFim = dataFim,
            diaInteiro = false,
            local = "Salão do Capítulo",
            gestaoId = null,
            criadoPorId = UUID.randomUUID(),
            participantesIds = participantesIds,
            criadoPorMembroId = null,
            clock = fixedClock,
        )

    private fun buildMembro(id: UUID = UUID.randomUUID()): Membro =
        Membro(
            id = id,
            email = "membro@test.com",
            nome = "Membro Teste",
            idDeMolay = "12345",
            dataNascimento = LocalDate.of(2000, 1, 1),
            dataIniciacao = LocalDate.of(2015, 1, 1),
            dataElevacao = null,
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
        )
}
