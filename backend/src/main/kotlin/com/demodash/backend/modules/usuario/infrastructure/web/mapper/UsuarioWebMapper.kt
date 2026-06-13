package com.demodash.backend.modules.usuario.infrastructure.web.mapper

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
abstract class UsuarioWebMapper {
    fun toCommand(request: AtualizarUsuarioRequest): AtualizarUsuarioUseCase.AtualizarUsuarioCommand =
        AtualizarUsuarioUseCase.AtualizarUsuarioCommand(
            nome = request.nome,
            dataNascimento = request.dataNascimento,
            idDeMolay = request.idDeMolay,
            dataIniciacao = request.dataIniciacao,
            dataElevacao = request.dataElevacao,
        )

    @Mapping(target = "statusMembro", ignore = true)
    @Mapping(target = "id", source = "usuario.id")
    @Mapping(target = "username", source = "usuario.username")
    @Mapping(target = "email", source = "usuario.email")
    @Mapping(target = "ativo", source = "usuario.ativo")
    @Mapping(target = "bloqueado", source = "usuario.bloqueado")
    @Mapping(target = "pendenteAtivacao", source = "usuario.pendenteAtivacao")
    @Mapping(target = "superuser", source = "usuario.superuser")
    @Mapping(target = "createdAt", source = "usuario.createdAt")
    @Mapping(target = "updatedAt", source = "usuario.updatedAt")
    @Mapping(target = "nome", source = "membro.nome")
    @Mapping(target = "idDeMolay", source = "membro.idDeMolay")
    @Mapping(target = "dataNascimento", source = "membro.dataNascimento")
    @Mapping(target = "dataIniciacao", source = "membro.dataIniciacao")
    @Mapping(target = "dataElevacao", source = "membro.dataElevacao")
    abstract fun toResponse(
        usuario: Usuario,
        membro: Membro?,
    ): UsuarioResponse

    @Mapping(target = "id", source = "usuario.id")
    @Mapping(target = "email", source = "usuario.email")
    @Mapping(target = "nome", source = "membro.nome")
    @Mapping(target = "bloqueado", source = "usuario.bloqueado")
    @Mapping(target = "pendenteAtivacao", source = "usuario.pendenteAtivacao")
    @Mapping(target = "authorities", source = "authorities")
    @Mapping(target = "createdAt", source = "usuario.createdAt")
    @Mapping(target = "updatedAt", source = "usuario.updatedAt")
    @Mapping(target = "membroId", source = "membro.id")
    @Mapping(target = "idDeMolay", source = "membro.idDeMolay")
    @Mapping(target = "dataNascimento", source = "membro.dataNascimento")
    @Mapping(target = "dataIniciacao", source = "membro.dataIniciacao")
    @Mapping(target = "dataElevacao", source = "membro.dataElevacao")
    abstract fun toMeResponse(
        usuario: Usuario,
        membro: Membro?,
        authorities: List<String>,
    ): MeResponse
}
