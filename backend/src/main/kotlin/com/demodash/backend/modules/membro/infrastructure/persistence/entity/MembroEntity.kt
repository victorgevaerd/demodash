package com.demodash.backend.modules.membro.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "TB_MEMBROS")
data class MembroEntity(
    @Id
    @Column(name = "ID", nullable = false)
    val id: UUID,
    @Column(name = "NM_NOME", nullable = false, length = 120)
    val nome: String,
    @Column(name = "EMAIL", nullable = false, unique = true, length = 254)
    val email: String,
    @Column(name = "ID_DEMOLAY", nullable = false, unique = true, length = 20)
    val idDeMolay: String,
    @Column(name = "DT_NASCIMENTO", nullable = false)
    val dataNascimento: LocalDate?,
    @Column(name = "DT_INICIACAO", nullable = false)
    val dataIniciacao: LocalDate?,
    @Column(name = "DT_ELEVACAO")
    val dataElevacao: LocalDate?,
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    val createdAt: Instant,
    @Column(name = "UPDATED_AT", nullable = false)
    val updatedAt: Instant,
)
