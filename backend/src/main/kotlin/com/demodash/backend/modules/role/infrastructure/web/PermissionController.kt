package com.demodash.backend.modules.role.infrastructure.web

import com.demodash.backend.modules.role.application.port.ListarPermissionsUseCase
import com.demodash.backend.modules.role.infrastructure.web.dto.PermissionResponse
import com.demodash.backend.modules.role.infrastructure.web.mapper.PermissionWebMapper
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/permissions")
class PermissionController(
    private val listarPermissionsUseCase: ListarPermissionsUseCase,
    private val webMapper: PermissionWebMapper,
) {
    @GetMapping
    @PreAuthorize("hasAuthority('PERMISSION:LISTAR')")
    fun listarPermissions(
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<List<PermissionResponse>> {
        val permissions = listarPermissionsUseCase.execute(principal.superuser)
        return ResponseEntity.ok(permissions.map { webMapper.toResponse(it) })
    }
}
