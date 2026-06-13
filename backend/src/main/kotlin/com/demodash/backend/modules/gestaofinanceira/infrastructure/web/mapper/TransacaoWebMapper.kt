package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TransacaoResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface TransacaoWebMapper {
    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNome", source = "categoria.nome")
    fun toResponse(transacao: Transacao): TransacaoResponse
}
