package com.demodash.backend.modules.gestaofinanceira.infrastructure.web

import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarResumoFinanceiroUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieMensalUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.ConsultarSerieTemporalUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.ListarTotaisPorCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.Granularidade
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.PontoSerieResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.ResumoFinanceiroResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TotalMensalResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TotalPorCategoriaResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper.RelatorioFinanceiroWebMapper
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.YearMonth

@RestController
@RequestMapping("/v1/financeiro")
class RelatorioFinanceiroController(
    private val consultarResumoFinanceiroUseCase: ConsultarResumoFinanceiroUseCase,
    private val listarTotaisPorCategoriaUseCase: ListarTotaisPorCategoriaUseCase,
    private val consultarSerieTemporalUseCase: ConsultarSerieTemporalUseCase,
    private val consultarSerieMensalUseCase: ConsultarSerieMensalUseCase,
    private val webMapper: RelatorioFinanceiroWebMapper,
) {
    @GetMapping("/resumo")
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun resumo(
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") mes: YearMonth,
    ): ResumoFinanceiroResponse {
        val command = ConsultarResumoFinanceiroUseCase.ConsultarResumoFinanceiroCommand(mes = mes)
        return webMapper.toResponse(consultarResumoFinanceiroUseCase.execute(command))
    }

    @GetMapping("/por-categoria")
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun porCategoria(
        @RequestParam tipo: TipoTransacao,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") mes: YearMonth,
    ): List<TotalPorCategoriaResponse> {
        val command = ListarTotaisPorCategoriaUseCase.ListarTotaisPorCategoriaCommand(tipo = tipo, mes = mes)
        return listarTotaisPorCategoriaUseCase.execute(command).map(webMapper::toResponse)
    }

    @GetMapping("/serie-temporal")
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun serieTemporal(
        @RequestParam tipo: TipoTransacao,
        @RequestParam granularidade: Granularidade,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) inicio: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) fim: LocalDate,
    ): List<PontoSerieResponse> {
        val command =
            ConsultarSerieTemporalUseCase.ConsultarSerieTemporalCommand(
                tipo = tipo,
                granularidade = granularidade,
                inicio = inicio,
                fim = fim,
            )
        return consultarSerieTemporalUseCase.execute(command).map(webMapper::toResponse)
    }

    @GetMapping("/serie-mensal")
    @PreAuthorize("hasAuthority('FINANCEIRO:LER_TUDO')")
    fun serieMensal(
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") inicio: YearMonth,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") fim: YearMonth,
    ): List<TotalMensalResponse> {
        val command = ConsultarSerieMensalUseCase.ConsultarSerieMensalCommand(inicio = inicio, fim = fim)
        return consultarSerieMensalUseCase.execute(command).map(webMapper::toResponse)
    }
}
