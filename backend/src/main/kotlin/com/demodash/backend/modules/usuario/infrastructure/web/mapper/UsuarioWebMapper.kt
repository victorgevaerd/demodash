package com.demodash.backend.modules.usuario.infrastructure.web.mapper

import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface UsuarioWebMapper {
    fun toCommand(request: CriarUsuarioRequest): CriarUsuarioUseCase.CriarUsuarioCommand

    fun toCommand(request: AtualizarUsuarioRequest): AtualizarUsuarioUseCase.AtualizarUsuarioCommand

    fun toResponse(domain: Usuario): UsuarioResponse

    // authorities não existe em Usuario — preenchido pelo controller a partir do SecurityContext.
    @Mapping(target = "authorities", expression = "java(java.util.Collections.emptyList())")
    fun toMeResponse(domain: Usuario): MeResponse
}
