package com.demodash.backend.modules.usuario.infrastructure.persistence.mapper

import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.persistence.entity.UsuarioEntity
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface UsuarioPersistenceMapper {
    fun toDomain(entity: UsuarioEntity): Usuario

    @Mapping(target = "roles", expression = "java(java.util.Collections.emptySet())")
    fun toEntity(domain: Usuario): UsuarioEntity
}
