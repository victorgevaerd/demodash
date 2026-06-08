package com.demodash.backend.modules.transparencia.infrastructure.web.mapper

import com.demodash.backend.modules.transparencia.domain.model.ResumoFinanceiro
import com.demodash.backend.modules.transparencia.domain.model.TotalMensal
import com.demodash.backend.modules.transparencia.domain.model.TotalPorCategoria
import com.demodash.backend.modules.transparencia.infrastructure.web.dto.ResumoFinanceiroResponse
import com.demodash.backend.modules.transparencia.infrastructure.web.dto.TotalMensalResponse
import com.demodash.backend.modules.transparencia.infrastructure.web.dto.TotalPorCategoriaResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface ResumoFinanceiroWebMapper {
    @Mapping(target = "porCategoria", source = "porCategoria")
    @Mapping(target = "serieMensal", source = "serieMensal")
    fun toResponse(resumo: ResumoFinanceiro): ResumoFinanceiroResponse

    fun toResponse(totalPorCategoria: TotalPorCategoria): TotalPorCategoriaResponse

    @Mapping(target = "mes", expression = "java(totalMensal.getMes().toString())")
    fun toResponse(totalMensal: TotalMensal): TotalMensalResponse
}
