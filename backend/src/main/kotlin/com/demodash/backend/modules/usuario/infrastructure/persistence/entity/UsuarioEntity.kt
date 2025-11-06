package com.demodash.backend.modules.usuario.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_USUARIOS")
data class UsuarioEntity(
    @Id
    @Column(name = "ID")
    val id: UUID,
    @Column(name = "USERNAME")
    val username: String,
    @Column(name = "EMAIL")
    val email: String,
    @Column(name = "PASSWORD_HASH")
    val passwordHash: String,
    @Column(name = "CREATED_AT", updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT")
    val updatedAt: Instant,
)
