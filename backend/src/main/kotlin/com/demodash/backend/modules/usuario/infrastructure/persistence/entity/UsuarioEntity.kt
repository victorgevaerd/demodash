package com.demodash.backend.modules.usuario.infrastructure.persistence.entity

import com.demodash.backend.modules.role.infrastructure.persistence.entity.RoleEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import org.hibernate.annotations.SQLJoinTableRestriction
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_USUARIOS")
data class UsuarioEntity(
    @Id
    @Column(name = "ID", unique = true, nullable = false)
    val id: UUID,
    @Column(name = "USERNAME", unique = true, nullable = false)
    val username: String,
    @Column(name = "EMAIL", unique = true, nullable = false)
    val email: String,
    @Column(name = "PASSWORD_HASH", nullable = false)
    val passwordHash: String,
    @Column(name = "SUPERUSER", nullable = false)
    val superuser: Boolean,
    // ativo é derivado: !bloqueado && !pendenteAtivacao. Persistido para compatibilidade com filtros existentes.
    @Column(name = "ST_ATIVO", nullable = false)
    val ativo: Boolean,
    @Column(name = "ST_BLOQUEADO", nullable = false)
    val bloqueado: Boolean,
    @Column(name = "ST_PENDENTE_ATIVACAO", nullable = false)
    val pendenteAtivacao: Boolean,
    @Column(name = "ST_DEVE_ALTERAR_SENHA", nullable = false)
    val deveAlterarSenha: Boolean,
    @Column(name = "MEMBRO_ID")
    val membroId: UUID?,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
    // Read-only: writes em RL_USUARIO_ROLES são feitas via AtribuirRoleService.
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "RL_USUARIO_ROLES",
        joinColumns = [JoinColumn(name = "USUARIO_ID", insertable = false, updatable = false)],
        inverseJoinColumns = [JoinColumn(name = "ROLE_ID", insertable = false, updatable = false)],
    )
    @SQLJoinTableRestriction("DATA_FIM IS NULL")
    val roles: Set<RoleEntity> = emptySet(),
) {
    override fun equals(other: Any?): Boolean = this === other || (other is UsuarioEntity && id == other.id)

    override fun hashCode(): Int = id.hashCode()
}
