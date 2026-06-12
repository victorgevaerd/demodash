package com.demodash.backend.modules.gestaofinanceira.infrastructure.web

import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.EditarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.ExcluirTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.ListarTransacoesUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.RegistrarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoFiltros
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.EditarTransacaoRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.RegistrarTransacaoRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TransacaoResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper.TransacaoWebMapper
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
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/v1/financeiro/transacoes")
class TransacaoController(
    private val registrarTransacaoUseCase: RegistrarTransacaoUseCase,
    private val listarTransacoesUseCase: ListarTransacoesUseCase,
    private val consultarTransacaoUseCase: ConsultarTransacaoUseCase,
    private val editarTransacaoUseCase: EditarTransacaoUseCase,
    private val excluirTransacaoUseCase: ExcluirTransacaoUseCase,
    private val webMapper: TransacaoWebMapper,
) {
    @PostMapping
    @PreAuthorize("hasAnyAuthority('FINANCEIRO:REGISTRAR_ENTRADA','FINANCEIRO:REGISTRAR_SAIDA')")
    fun registrar(
        @Valid @RequestBody request: RegistrarTransacaoRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<TransacaoResponse> {
        val command =
            RegistrarTransacaoUseCase.RegistrarTransacaoCommand(
                tipo = request.tipo,
                categoria = request.categoria,
                valor = request.valor,
                descricao = request.descricao,
                data = request.data,
                comprovanteUrl = request.comprovanteUrl,
                registradoPorId = principal.usuarioId,
                callerAuthorities = principal.authorityNames,
                callerSuperuser = principal.superuser,
            )
        val transacao = registrarTransacaoUseCase.execute(command)
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toResponse(transacao))
    }

    @GetMapping
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun listar(
        @RequestParam(required = false) tipo: TipoTransacao?,
        @RequestParam(required = false) categoria: List<CategoriaTransacao>?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) dataInicio: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) dataFim: LocalDate?,
        @PageableDefault(size = 20, sort = ["data", "createdAt"], direction = Sort.Direction.DESC) pageable: Pageable,
    ): Page<TransacaoResponse> {
        val command =
            ListarTransacoesUseCase.ListarTransacoesCommand(
                filtros =
                    TransacaoFiltros(
                        tipo = tipo,
                        categorias = categoria?.takeIf { it.isNotEmpty() },
                        dataInicio = dataInicio,
                        dataFim = dataFim,
                    ),
                pageable = pageable,
            )
        return listarTransacoesUseCase.execute(command).map(webMapper::toResponse)
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun consultar(
        @PathVariable id: UUID,
    ): TransacaoResponse = webMapper.toResponse(consultarTransacaoUseCase.execute(id))

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('FINANCEIRO:EDITAR')")
    fun editar(
        @PathVariable id: UUID,
        @Valid @RequestBody request: EditarTransacaoRequest,
    ): TransacaoResponse {
        val command =
            EditarTransacaoUseCase.EditarTransacaoCommand(
                id = id,
                categoria = request.categoria,
                valor = request.valor,
                descricao = request.descricao,
                data = request.data,
                comprovanteUrl = request.comprovanteUrl,
            )
        return webMapper.toResponse(editarTransacaoUseCase.execute(command))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('FINANCEIRO:DELETAR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun excluir(
        @PathVariable id: UUID,
    ) = excluirTransacaoUseCase.execute(id)
}
