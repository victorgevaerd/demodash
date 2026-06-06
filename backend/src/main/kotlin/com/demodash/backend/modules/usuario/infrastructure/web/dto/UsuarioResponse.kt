package com.demodash.backend.modules.usuario.infrastructure.web.dto

import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.common.security.serialization.OwnedResource
import com.demodash.backend.common.security.serialization.SensitiveField
import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class UsuarioResponse(
    val id: UUID,
    val username: String,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO, Permissao.USUARIO_EDITAR], allowOwner = true)
    val email: String?,
    val nome: String?,
    val ativo: Boolean,
    val bloqueado: Boolean,
    val pendenteAtivacao: Boolean,
    val superuser: Boolean,
    val statusMembro: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO, Permissao.USUARIO_EDITAR], allowOwner = true)
    val idDeMolay: String?,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO, Permissao.USUARIO_EDITAR], allowOwner = true)
    val dataNascimento: LocalDate?,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO, Permissao.USUARIO_EDITAR], allowOwner = true)
    val dataIniciacao: LocalDate?,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO, Permissao.USUARIO_EDITAR], allowOwner = true)
    val dataElevacao: LocalDate?,
) : OwnedResource {
    @get:JsonIgnore
    override val ownerId: UUID get() = id
}
