package com.demodash.backend.modules.ativacao.infrastructure.persistence.mapper

import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import com.demodash.backend.modules.ativacao.infrastructure.persistence.entity.TokenAtivacaoEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface TokenAtivacaoPersistenceMapper {
    fun toDomain(entity: TokenAtivacaoEntity): TokenAtivacao

    fun toEntity(domain: TokenAtivacao): TokenAtivacaoEntity
}
