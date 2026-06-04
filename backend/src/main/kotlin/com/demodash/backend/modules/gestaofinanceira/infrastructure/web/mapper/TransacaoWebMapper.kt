package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.mapper

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto.TransacaoResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface TransacaoWebMapper {
    fun toResponse(transacao: Transacao): TransacaoResponse
}
