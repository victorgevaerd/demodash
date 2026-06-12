package com.demodash.backend.modules.membro.infrastructure.web

import com.demodash.backend.modules.membro.application.port.ListarMembrosUseCase
import com.demodash.backend.modules.membro.infrastructure.web.dto.MembroResumoResponse
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/membros")
class MembroController(
    private val listarMembrosUseCase: ListarMembrosUseCase,
) {
    @GetMapping
    @PreAuthorize("hasAnyAuthority('CALENDARIO:CRIAR', 'CALENDARIO:EDITAR')")
    fun listar(): List<MembroResumoResponse> =
        listarMembrosUseCase
            .execute()
            .map { MembroResumoResponse(it.id, it.nome) }
            .sortedBy { it.nome }
}
