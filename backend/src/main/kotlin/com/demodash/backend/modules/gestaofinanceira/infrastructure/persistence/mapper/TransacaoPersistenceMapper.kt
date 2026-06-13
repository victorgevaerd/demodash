package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.mapper

import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.CategoriaFinanceiraEntity
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring", uses = [CategoriaFinanceiraPersistenceMapper::class])
interface TransacaoPersistenceMapper {
    fun toDomain(entity: TransacaoEntity): Transacao

    @Mapping(target = "id", source = "domain.id")
    @Mapping(target = "tipo", source = "domain.tipo")
    @Mapping(target = "categoria", source = "categoriaEntity")
    @Mapping(target = "descricao", source = "domain.descricao")
    @Mapping(target = "createdAt", source = "domain.createdAt")
    @Mapping(target = "updatedAt", source = "domain.updatedAt")
    fun toEntity(
        domain: Transacao,
        categoriaEntity: CategoriaFinanceiraEntity,
    ): TransacaoEntity
}
