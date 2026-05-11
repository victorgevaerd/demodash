package com.demodash.backend.modules.membro.domain.model

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.util.UUID

data class Membro(
    val id: UUID,
    val email: String,
    val nome: String,
    val idDeMolay: String,
    val dataNascimento: LocalDate?,
    val dataIniciacao: LocalDate?,
    val dataElevacao: LocalDate?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    // Regra oficial DeMolay: idade < 21 → ATIVO; idade ≥ 21 → SENIOR.
    fun calcularStatus(dataInteresse: LocalDate = LocalDate.now()): StatusMembro {
        if (dataNascimento == null || dataIniciacao == null) return StatusMembro.INCOMPLETO
        val idade = Period.between(dataNascimento, dataInteresse).years
        return if (idade < 21) StatusMembro.ATIVO else StatusMembro.SENIOR
    }

    companion object {
        fun create(
            email: String,
            nome: String,
            idDeMolay: String,
            dataNascimento: LocalDate?,
            dataIniciacao: LocalDate?,
            dataElevacao: LocalDate?,
            clock: Clock,
        ): Membro {
            val now = clock.instant()
            return Membro(
                id = UUID.randomUUID(),
                email = email,
                nome = nome,
                idDeMolay = idDeMolay,
                dataNascimento = dataNascimento,
                dataIniciacao = dataIniciacao,
                dataElevacao = dataElevacao,
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}
