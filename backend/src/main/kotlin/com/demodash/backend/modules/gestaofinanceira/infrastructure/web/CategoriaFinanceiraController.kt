package com.demodash.backend.modules.gestaofinanceira.infrastructure.web

import com.demodash.backend.modules.gestaofinanceira.application.port.BuscarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.CriarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.DeletarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.EditarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.ListarCategoriasUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.CategoriaResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.CriarCategoriaRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.EditarCategoriaRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper.CategoriaFinanceiraWebMapper
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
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
import java.util.UUID

@RestController
@RequestMapping("/v1/financeiro/categorias")
class CategoriaFinanceiraController(
    private val criarCategoriaUseCase: CriarCategoriaUseCase,
    private val editarCategoriaUseCase: EditarCategoriaUseCase,
    private val deletarCategoriaUseCase: DeletarCategoriaUseCase,
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val buscarCategoriaUseCase: BuscarCategoriaUseCase,
    private val webMapper: CategoriaFinanceiraWebMapper,
) {
    @GetMapping
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun listar(
        @RequestParam(required = false) tipo: TipoTransacao?,
    ): List<CategoriaResponse> = listarCategoriasUseCase.execute(tipo).map(webMapper::toResponse)

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun consultar(
        @PathVariable id: UUID,
    ): CategoriaResponse = webMapper.toResponse(buscarCategoriaUseCase.execute(id))

    @PostMapping
    @PreAuthorize("hasAuthority('FINANCEIRO:CATEGORIA_CRIAR')")
    fun criar(
        @Valid @RequestBody request: CriarCategoriaRequest,
    ): ResponseEntity<CategoriaResponse> {
        val categoria = criarCategoriaUseCase.execute(webMapper.toCommand(request))
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toResponse(categoria))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('FINANCEIRO:CATEGORIA_EDITAR')")
    fun editar(
        @PathVariable id: UUID,
        @Valid @RequestBody request: EditarCategoriaRequest,
    ): CategoriaResponse = webMapper.toResponse(editarCategoriaUseCase.execute(id, webMapper.toCommand(request)))

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('FINANCEIRO:CATEGORIA_DELETAR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun excluir(
        @PathVariable id: UUID,
    ) = deletarCategoriaUseCase.execute(id)
}
