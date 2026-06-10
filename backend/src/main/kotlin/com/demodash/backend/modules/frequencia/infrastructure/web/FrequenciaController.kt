package com.demodash.backend.modules.frequencia.infrastructure.web

import com.demodash.backend.common.exception.domain.OperacaoInvalidaException
import com.demodash.backend.modules.frequencia.application.port.ConsultarFrequenciaMembroUseCase
import com.demodash.backend.modules.frequencia.application.port.ConsultarMinhaFrequenciaUseCase
import com.demodash.backend.modules.frequencia.application.port.ListarFrequenciaMembrosUseCase
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.HistoricoFrequenciaMembroResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ResumoFrequenciaMembroResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.mapper.FrequenciaWebMapper
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/v1/frequencia")
class FrequenciaController(
    private val consultarMinhaFrequenciaUseCase: ConsultarMinhaFrequenciaUseCase,
    private val consultarFrequenciaMembroUseCase: ConsultarFrequenciaMembroUseCase,
    private val listarFrequenciaMembrosUseCase: ListarFrequenciaMembrosUseCase,
    private val webMapper: FrequenciaWebMapper,
) {
    @GetMapping("/me")
    fun consultarMinhaFrequencia(
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): HistoricoFrequenciaMembroResponse {
        val membroId =
            principal.membroId
                ?: throw OperacaoInvalidaException(
                    message = "Superusuário não está vinculado a um Membro.",
                    userAction = "Esta operação é disponível apenas para membros do Capítulo.",
                    errorCode = "SUPERUSER_SEM_MEMBRO",
                )
        return webMapper.toHistoricoResponse(consultarMinhaFrequenciaUseCase.execute(membroId))
    }

    @GetMapping("/membros")
    @PreAuthorize("hasAuthority('FREQUENCIA:LER_TODOS')")
    fun listarFrequenciaMembros(
        // Ordem padrão por totalPresencas desc (campo presente na query JPQL de agregação).
        // Para ordernar por nome, seria necessário JOIN com TB_MEMBROS — melhoria futura.
        @PageableDefault(size = 20, sort = ["totalPresencas"], direction = Sort.Direction.DESC) pageable: Pageable,
    ): Page<ResumoFrequenciaMembroResponse> =
        listarFrequenciaMembrosUseCase.execute(pageable).map(webMapper::toResumoResponse)

    @GetMapping("/membros/{membroId}")
    @PreAuthorize("hasAuthority('FREQUENCIA:LER_TODOS')")
    fun consultarFrequenciaMembro(
        @PathVariable membroId: UUID,
    ): HistoricoFrequenciaMembroResponse =
        webMapper.toHistoricoResponse(consultarFrequenciaMembroUseCase.execute(membroId))
}
