package com.demodash.backend.modules.usuario.domain.model

import java.time.Clock
import java.time.Instant
import java.util.UUID

data class Usuario(
    val id: UUID,
    val username: String,
    val email: String,
    val passwordHash: String,
    val superuser: Boolean = false,
    // bloqueado=true: conta suspensa por admin (PATCH /desativar).
    val bloqueado: Boolean = false,
    // pendenteAtivacao=true: conta criada pelo admin, usuário ainda não completou o setup inicial.
    val pendenteAtivacao: Boolean = false,
    val deveAlterarSenha: Boolean = false,
    // nullable apenas quando superuser=true (CHECK constraint ck_usuario_membro_or_superuser no BD)
    val membroId: UUID? = null,
    val roleIds: Set<UUID> = emptySet(),
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    // Derivado: o usuário pode usar o sistema apenas quando não está bloqueado E não está pendente.
    // Fica fora do equals/hashCode/copy gerados pelo data class — não é campo de construtor.
    val ativo: Boolean get() = !bloqueado && !pendenteAtivacao

    companion object {
        fun create(
            username: String,
            email: String,
            passwordHash: String,
            clock: Clock,
            superuser: Boolean = false,
            bloqueado: Boolean = false,
            pendenteAtivacao: Boolean = false,
            deveAlterarSenha: Boolean = false,
            membroId: UUID? = null,
            roleIds: Set<UUID> = emptySet(),
        ): Usuario {
            val now = clock.instant()
            return Usuario(
                id = UUID.randomUUID(),
                username = username,
                email = email,
                passwordHash = passwordHash,
                superuser = superuser,
                bloqueado = bloqueado,
                pendenteAtivacao = pendenteAtivacao,
                deveAlterarSenha = deveAlterarSenha,
                membroId = membroId,
                roleIds = roleIds,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
