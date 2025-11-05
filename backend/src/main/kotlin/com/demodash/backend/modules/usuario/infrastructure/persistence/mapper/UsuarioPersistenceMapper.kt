package com.demodash.backend.modules.usuario.infrastructure.persistence.mapper

import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.persistence.entity.UsuarioEntity
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface UsuarioPersistenceMapper {
    fun toDomain(entity: UsuarioEntity): Usuario

    fun toEntity(domain: Usuario): UsuarioEntity
}
