package com.demodash.backend.modules.role.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "TB_PERMISSIONS")
data class PermissionEntity(
    @Id
    @Column(name = "ID", nullable = false)
    val id: UUID,
    @Column(name = "NOME", nullable = false, unique = true, length = 80)
    val nome: String,
    @Column(name = "SISTEMA", nullable = false)
    val sistema: Boolean,
) {
    override fun equals(other: Any?): Boolean = this === other || (other is PermissionEntity && id == other.id)

    override fun hashCode(): Int = id.hashCode()
}
