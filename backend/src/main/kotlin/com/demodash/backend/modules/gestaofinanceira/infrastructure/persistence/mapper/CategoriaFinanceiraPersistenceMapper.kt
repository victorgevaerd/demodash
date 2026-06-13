package com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.mapper

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaFinanceira
import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.CategoriaFinanceiraEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface CategoriaFinanceiraPersistenceMapper {
    fun toDomain(entity: CategoriaFinanceiraEntity): CategoriaFinanceira

    fun toEntity(domain: CategoriaFinanceira): CategoriaFinanceiraEntity
}
