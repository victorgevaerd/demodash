package com.demodash.backend.modules.transparencia.infrastructure.web

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.transparencia.application.port.ConsultarResumoFinanceiroUseCase
import com.demodash.backend.modules.transparencia.domain.port.ResumoFinanceiroFiltros
import com.demodash.backend.modules.transparencia.infrastructure.web.dto.ResumoFinanceiroResponse
import com.demodash.backend.modules.transparencia.infrastructure.web.mapper.ResumoFinanceiroWebMapper
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/v1/transparencia")
class TransparenciaController(
    private val consultarResumoFinanceiroUseCase: ConsultarResumoFinanceiroUseCase,
    private val webMapper: ResumoFinanceiroWebMapper,
) {
    @GetMapping("/financeiro/resumo")
    @PreAuthorize("hasAuthority('TRANSPARENCIA:LER')")
    fun resumoFinanceiro(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) dataInicio: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) dataFim: LocalDate?,
        @RequestParam(required = false) tipo: TipoTransacao?,
        @RequestParam(required = false) categoria: CategoriaTransacao?,
    ): ResumoFinanceiroResponse {
        val command =
            ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand(
                filtros =
                    ResumoFinanceiroFiltros(
                        dataInicio = dataInicio,
                        dataFim = dataFim,
                        tipo = tipo,
                        categoria = categoria,
                    ),
            )
        return webMapper.toResponse(consultarResumoFinanceiroUseCase.execute(command))
    }
}
