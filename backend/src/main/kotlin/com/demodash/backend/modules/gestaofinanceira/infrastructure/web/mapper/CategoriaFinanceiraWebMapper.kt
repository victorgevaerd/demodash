package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper

import com.demodash.backend.modules.gestaofinanceira.application.port.CriarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.application.port.EditarCategoriaUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.CategoriaResponse
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.CriarCategoriaRequest
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.EditarCategoriaRequest
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface CategoriaFinanceiraWebMapper {
    fun toCommand(request: CriarCategoriaRequest): CriarCategoriaUseCase.CriarCategoriaCommand

    fun toCommand(request: EditarCategoriaRequest): EditarCategoriaUseCase.EditarCategoriaCommand

    fun toResponse(domain: CategoriaFinanceira): CategoriaResponse
}
