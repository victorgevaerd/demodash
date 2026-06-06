package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.mapper

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface TransacaoPersistenceMapper {
    fun toDomain(entity: TransacaoEntity): Transacao

    fun toEntity(domain: Transacao): TransacaoEntity
}
