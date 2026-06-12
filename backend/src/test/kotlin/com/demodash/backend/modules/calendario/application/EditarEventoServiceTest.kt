package com.demodash.backend.modules.calendario.application

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.calendario.application.impl.EditarEventoService
import com.demodash.backend.modules.calendario.application.impl.ValidarParticipantesService
import com.demodash.backend.modules.calendario.application.port.EditarEventoUseCase
import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoRepository
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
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
import org.mockito.kotlin.doThrow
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

    @Mock private lateinit var validarParticipantes: ValidarParticipantesService

    @Mock private lateinit var usuarioRepository: UsuarioRepository

    private val fixedClock = Clock.fixed(Instant.parse("2026-06-05T12:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: EditarEventoUseCase

    private val dataInicio = Instant.parse("2026-06-20T19:00:00Z")
    private val eventoId = UUID.randomUUID()
    private val criadorId = UUID.randomUUID()
    private val criadorMembroId = UUID.randomUUID()

    private val criadorUsuario = buildUsuario(criadorId, criadorMembroId)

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
                participantesIds = emptySet(),
                criadoPorMembroId = criadorMembroId,
                clock = fixedClock,
            ).copy(id = eventoId)

    @BeforeEach
    fun setup() {
        service = EditarEventoService(eventoRepository, validarParticipantes, usuarioRepository, fixedClock)
    }

    /** Configura o stub do criador — usado pelos testes que chegam até a re-inclusão do criador. */
    private fun stubCriador() = whenever(usuarioRepository.findById(criadorId)).thenReturn(criadorUsuario)

    private fun baseCommand(
        titulo: String = eventoExistente.titulo,
        descricao: String? = eventoExistente.descricao,
        tipo: TipoEvento = eventoExistente.tipo,
        dataInicio: Instant = eventoExistente.dataInicio,
        dataFim: Instant? = eventoExistente.dataFim,
        diaInteiro: Boolean = eventoExistente.diaInteiro,
        local: String? = eventoExistente.local,
        gestaoId: UUID? = eventoExistente.gestaoId,
        participantesIds: Set<UUID> = emptySet(),
    ) = EditarEventoUseCase.EditarEventoCommand(
        id = eventoId,
        titulo = titulo,
        descricao = descricao,
        tipo = tipo,
        dataInicio = dataInicio,
        dataFim = dataFim,
        diaInteiro = diaInteiro,
        local = local,
        gestaoId = gestaoId,
        participantesIds = participantesIds,
    )

    @Nested
    @DisplayName("Edição com sucesso")
    inner class Sucesso {
        @Test
        @DisplayName("Deve editar apenas o título, preservando os demais campos")
        fun `deve editar apenas o titulo preservando os demais campos`() {
            stubCriador()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val result = service.execute(baseCommand(titulo = "Sessão Ordinária Atualizada"))

            assertThat(result.titulo).isEqualTo("Sessão Ordinária Atualizada")
            assertThat(result.descricao).isEqualTo("Descrição original")
            assertThat(result.tipo).isEqualTo(TipoEvento.SESSAO)
            assertThat(result.dataInicio).isEqualTo(dataInicio)
            verify(eventoRepository).atualizar(any())
        }

        @Test
        @DisplayName("Deve limpar descrição quando enviada como null (PUT substitui completamente)")
        fun `deve limpar descricao quando enviada como null`() {
            stubCriador()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val result = service.execute(baseCommand(descricao = null))

            assertThat(result.descricao).isNull()
        }

        @Test
        @DisplayName("Deve limpar local quando enviado como null")
        fun `deve limpar local quando enviado como null`() {
            stubCriador()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val result = service.execute(baseCommand(local = null))

            assertThat(result.local).isNull()
        }

        @Test
        @DisplayName("Deve atualizar data de início e término com valores válidos")
        fun `deve atualizar datas com valores validos`() {
            stubCriador()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val novaDataInicio = Instant.parse("2026-07-10T19:00:00Z")
            val novaDataFim = Instant.parse("2026-07-10T22:00:00Z")

            val result = service.execute(baseCommand(dataInicio = novaDataInicio, dataFim = novaDataFim))

            assertThat(result.dataInicio).isEqualTo(novaDataInicio)
            assertThat(result.dataFim).isEqualTo(novaDataFim)
        }

        @Test
        @DisplayName("Deve sempre re-incluir o criador como participante na edição")
        fun `deve re-incluir criador como participante na edicao`() {
            stubCriador()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            // Passa lista vazia — o criador deve ser adicionado pelo serviço
            val result = service.execute(baseCommand(participantesIds = emptySet()))

            assertThat(result.participantesIds).contains(criadorMembroId)
        }

        @Test
        @DisplayName("Deve aceitar participantes quando validação passa")
        fun `deve aceitar participantes existentes`() {
            stubCriador()
            val membroId = UUID.randomUUID()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val result = service.execute(baseCommand(participantesIds = setOf(membroId)))

            assertThat(result.participantesIds).contains(membroId)
            verify(validarParticipantes).validar(setOf(membroId))
        }

        @Test
        @DisplayName("Deve permitir edição mesmo quando o criador do evento foi deletado")
        fun `deve permitir edicao quando criador foi deletado`() {
            whenever(usuarioRepository.findById(criadorId)).thenReturn(null)
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            whenever(eventoRepository.atualizar(any())).thenAnswer { it.getArgument(0) as Evento }

            val result = service.execute(baseCommand(titulo = "Título Atualizado"))

            assertThat(result.titulo).isEqualTo("Título Atualizado")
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

            val command = baseCommand().copy(id = idInexistente)

            assertThrows<ResourceNotFoundException> { service.execute(command) }
        }

        @Test
        @DisplayName("Deve lançar ValidacaoException quando dataFim é anterior à dataInicio")
        fun `deve lancar ValidacaoException quando dataFim e anterior a dataInicio`() {
            stubCriador()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)

            val dataFimInvalida = dataInicio.minusSeconds(3600)

            assertThrows<ValidacaoException> {
                service.execute(baseCommand(dataFim = dataFimInvalida))
            }
        }

        @Test
        @DisplayName("Deve lançar ValidacaoException quando participante não existe")
        fun `deve lancar ValidacaoException quando participante nao existe`() {
            val idInexistente = UUID.randomUUID()
            whenever(eventoRepository.buscarPorId(eventoId)).thenReturn(eventoExistente)
            doThrow(ValidacaoException("Participante não encontrado.", "Verifique os membros."))
                .whenever(validarParticipantes)
                .validar(setOf(idInexistente))

            assertThrows<ValidacaoException> {
                service.execute(baseCommand(participantesIds = setOf(idInexistente)))
            }
        }
    }

    private fun buildUsuario(
        id: UUID,
        membroId: UUID?,
    ): Usuario =
        Usuario(
            id = id,
            username = "criador",
            email = "criador@test.com",
            passwordHash = "hash",
            superuser = false,
            bloqueado = false,
            pendenteAtivacao = false,
            deveAlterarSenha = false,
            membroId = membroId,
            roleIds = emptySet(),
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
        )
}
