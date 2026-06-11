package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper

import com.demodash.backend.modules.gestaofinanceira.domain.model.PontoSerie
import com.demodash.backend.modules.gestaofinanceira.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalMensal
import com.demodash.backend.modules.gestaofinanceira.domain.model.TotalPorCategoria
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.PontoSerieResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.ResumoFinanceiroResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TotalMensalResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TotalPorCategoriaResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface RelatorioFinanceiroWebMapper {
    fun toResponse(resumo: ResumoFinanceiro): ResumoFinanceiroResponse

    fun toResponse(total: TotalPorCategoria): TotalPorCategoriaResponse

    fun toResponse(ponto: PontoSerie): PontoSerieResponse

    @Mapping(target = "mes", expression = "java(totalMensal.getMes().toString())")
    fun toResponse(totalMensal: TotalMensal): TotalMensalResponse
}
