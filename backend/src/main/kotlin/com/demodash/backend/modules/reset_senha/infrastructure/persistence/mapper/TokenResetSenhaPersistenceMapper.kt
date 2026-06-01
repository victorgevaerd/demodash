package com.demodash.backend.modules.reset_senha.infrastructure.persistence.mapper

import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import com.demodash.backend.modules.reset_senha.infrastructure.persistence.entity.TokenResetSenhaEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface TokenResetSenhaPersistenceMapper {
    fun toDomain(entity: TokenResetSenhaEntity): TokenResetSenha

    fun toEntity(domain: TokenResetSenha): TokenResetSenhaEntity
}
