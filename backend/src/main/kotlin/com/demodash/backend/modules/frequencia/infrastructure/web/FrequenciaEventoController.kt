package com.demodash.backend.modules.frequencia.infrastructure.web

import com.demodash.backend.modules.frequencia.application.port.ConsultarChamadaEventoUseCase
import com.demodash.backend.modules.frequencia.application.port.RegistrarPresencasUseCase
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ItemChamadaEventoResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.RegistrarPresencasRequest
import com.demodash.backend.modules.frequencia.infrastructure.web.mapper.FrequenciaWebMapper
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/v1/calendario/eventos/{eventoId}/frequencia")
class FrequenciaEventoController(
    private val consultarChamadaEventoUseCase: ConsultarChamadaEventoUseCase,
    private val registrarPresencasUseCase: RegistrarPresencasUseCase,
    private val webMapper: FrequenciaWebMapper,
) {
    @GetMapping
    @PreAuthorize("hasAuthority('FREQUENCIA:REGISTRAR') or hasAuthority('FREQUENCIA:LER_TODOS')")
    fun consultarChamada(
        @PathVariable eventoId: UUID,
    ): List<ItemChamadaEventoResponse> =
        consultarChamadaEventoUseCase
            .execute(eventoId)
            .map(webMapper::toItemChamadaResponse)

    @PutMapping
    @PreAuthorize("hasAuthority('FREQUENCIA:REGISTRAR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun registrarPresencas(
        @PathVariable eventoId: UUID,
        @Valid @RequestBody request: RegistrarPresencasRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ) {
        val command =
            RegistrarPresencasUseCase.RegistrarPresencasCommand(
                eventoId = eventoId,
                registradoPorId = principal.usuarioId,
                presencas =
                    request.presencas.map { item ->
                        RegistrarPresencasUseCase.ItemPresenca(
                            membroId = item.membroId,
                            presente = item.presente,
                        )
                    },
            )
        registrarPresencasUseCase.execute(command)
    }
}
