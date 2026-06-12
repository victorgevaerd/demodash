package com.demodash.backend.modules.usuario.infrastructure.web.dto

import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.common.security.serialization.OwnedResource
import com.demodash.backend.common.security.serialization.SensitiveField
import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class MeResponse(
    val id: UUID,
    val username: String,
    val email: String,
    val nome: String?,
    val superuser: Boolean,
    val ativo: Boolean,
    val bloqueado: Boolean,
    val pendenteAtivacao: Boolean,
    val deveAlterarSenha: Boolean,
    val membroId: UUID?,
    val authorities: List<String>,
    val createdAt: Instant,
    val updatedAt: Instant,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO], allowOwner = true)
    val idDeMolay: String?,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO], allowOwner = true)
    val dataNascimento: LocalDate?,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO], allowOwner = true)
    val dataIniciacao: LocalDate?,
    @get:SensitiveField(authority = [Permissao.USUARIO_LER_COMPLETO], allowOwner = true)
    val dataElevacao: LocalDate?,
) : OwnedResource {
    @get:JsonIgnore
    override val ownerId: UUID get() = id
}
