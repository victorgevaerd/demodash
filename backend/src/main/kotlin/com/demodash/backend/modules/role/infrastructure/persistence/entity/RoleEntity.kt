package com.demodash.backend.modules.role.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_ROLES")
class RoleEntity(
    @Id
    @Column(name = "ID", nullable = false)
    val id: UUID,
    @Column(name = "NOME", nullable = false, length = 60)
    val nome: String,
    @Column(name = "DESCRICAO", length = 255)
    val descricao: String?,
    @Column(name = "SISTEMA", nullable = false)
    val sistema: Boolean,
    @Column(name = "PADRAO", nullable = false)
    val padrao: Boolean,
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "RL_ROLE_PERMISSIONS",
        joinColumns = [JoinColumn(name = "ROLE_ID")],
        inverseJoinColumns = [JoinColumn(name = "PERMISSION_ID")],
    )
    val permissions: MutableSet<PermissionEntity> = mutableSetOf(),
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RoleEntity) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
