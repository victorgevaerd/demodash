package com.demodash.backend.modules.role.infrastructure.web

import com.demodash.backend.modules.role.application.port.BuscarRoleUseCase
import com.demodash.backend.modules.role.application.port.CriarRoleUseCase
import com.demodash.backend.modules.role.application.port.DeletarRoleUseCase
import com.demodash.backend.modules.role.application.port.EditarRoleUseCase
import com.demodash.backend.modules.role.application.port.GerenciarUsuariosDoRoleUseCase
import com.demodash.backend.modules.role.application.port.ListarRolesUseCase
import com.demodash.backend.modules.role.infrastructure.web.dto.AtualizarUsuariosDoRoleRequest
import com.demodash.backend.modules.role.infrastructure.web.dto.CriarRoleRequest
import com.demodash.backend.modules.role.infrastructure.web.dto.EditarRoleRequest
import com.demodash.backend.modules.role.infrastructure.web.dto.RoleResponse
import com.demodash.backend.modules.role.infrastructure.web.mapper.RoleWebMapper
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResumoResponse
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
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
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/v1/roles")
class RoleController(
    private val criarRoleUseCase: CriarRoleUseCase,
    private val editarRoleUseCase: EditarRoleUseCase,
    private val deletarRoleUseCase: DeletarRoleUseCase,
    private val listarRolesUseCase: ListarRolesUseCase,
    private val buscarRoleUseCase: BuscarRoleUseCase,
    private val gerenciarUsuariosDoRoleUseCase: GerenciarUsuariosDoRoleUseCase,
    private val webMapper: RoleWebMapper,
) {
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE:CRIAR')")
    fun criarRole(
        @Valid @RequestBody request: CriarRoleRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<RoleResponse> {
        val command = webMapper.toCommand(request)
        val role = criarRoleUseCase.execute(command, principal.superuser)
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toResponse(role))
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE:LISTAR')")
    fun listarRoles(
        @AuthenticationPrincipal principal: UsuarioPrincipal,
        @PageableDefault(size = 20, sort = ["nome"], direction = Sort.Direction.ASC) pageable: Pageable,
    ): ResponseEntity<Page<RoleResponse>> {
        val roles = listarRolesUseCase.execute(principal.superuser, pageable)
        return ResponseEntity.ok(roles.map { webMapper.toResponse(it) })
    }

    /**
     * Visualização de detalhe é gated pela mesma permissão da listagem (`ROLE:LISTAR`).
     * Caso futuro requeira distinção (ex.: `ROLE:VISUALIZAR`), criar nova entrada no enum
     * `Permissao` (que regenera seed e frontend automaticamente via codegen Maven).
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:LISTAR')")
    fun buscarRole(
        @PathVariable id: UUID,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<RoleResponse> {
        val role = buscarRoleUseCase.execute(id, principal.superuser)
        return ResponseEntity.ok(webMapper.toResponse(role))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:EDITAR')")
    fun editarRole(
        @PathVariable id: UUID,
        @Valid @RequestBody request: EditarRoleRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<RoleResponse> {
        val command = webMapper.toCommand(request)
        val role = editarRoleUseCase.execute(id, command, principal.superuser)
        return ResponseEntity.ok(webMapper.toResponse(role))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE:DELETAR')")
    fun deletarRole(
        @PathVariable id: UUID,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<Unit> {
        deletarRoleUseCase.execute(id, principal.superuser)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{id}/usuarios")
    @PreAuthorize("hasAuthority('USUARIO:LISTAR')")
    fun listarUsuariosDoRole(
        @PathVariable id: UUID,
    ): ResponseEntity<List<UsuarioResumoResponse>> {
        val usuarios = gerenciarUsuariosDoRoleUseCase.listarUsuarios(id)
        return ResponseEntity.ok(usuarios.map { UsuarioResumoResponse(it.id, it.username, it.ativo) })
    }

    @PutMapping("/{id}/usuarios")
    @PreAuthorize("hasAuthority('USUARIO:ATRIBUIR_ROLE')")
    fun atualizarUsuariosDoRole(
        @PathVariable id: UUID,
        @Valid @RequestBody request: AtualizarUsuariosDoRoleRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<Unit> {
        gerenciarUsuariosDoRoleUseCase.atualizarUsuarios(
            id,
            request.usuarioIds,
            principal.superuser,
            principal.usuarioId,
        )
        return ResponseEntity.noContent().build()
    }
}
