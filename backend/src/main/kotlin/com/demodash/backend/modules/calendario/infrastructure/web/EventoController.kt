package com.demodash.backend.modules.calendario.infrastructure.web

import com.demodash.backend.modules.calendario.application.port.ConsultarEventoUseCase
import com.demodash.backend.modules.calendario.application.port.CriarEventoUseCase
import com.demodash.backend.modules.calendario.application.port.EditarEventoUseCase
import com.demodash.backend.modules.calendario.application.port.ExcluirEventoUseCase
import com.demodash.backend.modules.calendario.application.port.ListarEventosUseCase
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import com.demodash.backend.modules.calendario.domain.port.EventoFiltros
import com.demodash.backend.modules.calendario.infrastructure.web.dto.CriarEventoRequest
import com.demodash.backend.modules.calendario.infrastructure.web.dto.EditarEventoRequest
import com.demodash.backend.modules.calendario.infrastructure.web.dto.EventoResponse
import com.demodash.backend.modules.calendario.infrastructure.web.mapper.EventoWebMapper
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/v1/calendario/eventos")
class EventoController(
    private val criarEventoUseCase: CriarEventoUseCase,
    private val listarEventosUseCase: ListarEventosUseCase,
    private val consultarEventoUseCase: ConsultarEventoUseCase,
    private val editarEventoUseCase: EditarEventoUseCase,
    private val excluirEventoUseCase: ExcluirEventoUseCase,
    private val webMapper: EventoWebMapper,
) {
    @PostMapping
    @PreAuthorize("hasAuthority('CALENDARIO:CRIAR')")
    fun criar(
        @Valid @RequestBody request: CriarEventoRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<EventoResponse> {
        val command =
            CriarEventoUseCase.CriarEventoCommand(
                titulo = request.titulo,
                descricao = request.descricao,
                tipo = request.tipo,
                dataInicio = request.dataInicio,
                dataFim = request.dataFim,
                diaInteiro = request.diaInteiro,
                local = request.local,
                gestaoId = request.gestaoId,
                criadoPorId = principal.usuarioId,
                participantesIds = request.participantesIds,
                criadoPorMembroId = principal.membroId,
            )
        val evento = criarEventoUseCase.execute(command)
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toResponse(evento))
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CALENDARIO:LER')")
    fun listar(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) de: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ate: LocalDate?,
        @RequestParam(required = false) tipo: TipoEvento?,
        @PageableDefault(size = 20, sort = ["dataInicio"], direction = Sort.Direction.ASC) pageable: Pageable,
    ): Page<EventoResponse> {
        val command =
            ListarEventosUseCase.ListarEventosCommand(
                filtros =
                    EventoFiltros(
                        de = de,
                        ate = ate,
                        tipo = tipo,
                    ),
                pageable = pageable,
            )
        return listarEventosUseCase.execute(command).map(webMapper::toResponse)
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CALENDARIO:LER')")
    fun consultar(
        @PathVariable id: UUID,
    ): EventoResponse = webMapper.toResponse(consultarEventoUseCase.execute(id))

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CALENDARIO:EDITAR')")
    fun editar(
        @PathVariable id: UUID,
        @Valid @RequestBody request: EditarEventoRequest,
    ): EventoResponse {
        val command =
            EditarEventoUseCase.EditarEventoCommand(
                id = id,
                titulo = request.titulo,
                descricao = request.descricao,
                tipo = request.tipo,
                dataInicio = request.dataInicio,
                dataFim = request.dataFim,
                diaInteiro = request.diaInteiro,
                local = request.local,
                gestaoId = request.gestaoId,
                participantesIds = request.participantesIds,
            )
        return webMapper.toResponse(editarEventoUseCase.execute(command))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CALENDARIO:DELETAR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun excluir(
        @PathVariable id: UUID,
    ) = excluirEventoUseCase.execute(id)
}
