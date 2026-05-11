package com.demodash.backend.modules.membro.domain

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.model.StatusMembro
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@DisplayName("Membro.calcularStatus")
class MembroCalcularStatusTest {
    private val fixedClock = Clock.fixed(Instant.parse("2025-05-11T12:00:00Z"), ZoneId.of("UTC"))

    private fun membro(
        dataNascimento: LocalDate?,
        dataIniciacao: LocalDate? = LocalDate.of(2020, 1, 1),
    ): Membro =
        Membro.create(
            email = "teste@demodash.com",
            nome = "Membro Teste",
            idDeMolay = "12345",
            dataNascimento = dataNascimento,
            dataIniciacao = dataIniciacao,
            dataElevacao = null,
            clock = fixedClock,
        )

    @Test
    @DisplayName("Deve retornar INCOMPLETO quando dataNascimento é null")
    fun `deve retornar INCOMPLETO quando dataNascimento e null`() {
        assertThat(membro(dataNascimento = null).calcularStatus()).isEqualTo(StatusMembro.INCOMPLETO)
    }

    @Test
    @DisplayName("Deve retornar INCOMPLETO quando dataIniciacao é null")
    fun `deve retornar INCOMPLETO quando dataIniciacao e null`() {
        val membro =
            Membro.create(
                email = "teste@demodash.com",
                nome = "Membro Teste",
                idDeMolay = "12345",
                dataNascimento = LocalDate.of(2010, 5, 11),
                dataIniciacao = null,
                dataElevacao = null,
                clock = fixedClock,
            )
        assertThat(membro.calcularStatus()).isEqualTo(StatusMembro.INCOMPLETO)
    }

    @Test
    @DisplayName("Deve retornar ATIVO para membro com 12 anos")
    fun `deve retornar ATIVO para membro com 12 anos`() {
        val dataInteresse = LocalDate.of(2025, 5, 11)
        val dataNascimento = LocalDate.of(2013, 5, 11) // exatamente 12 anos
        assertThat(membro(dataNascimento).calcularStatus(dataInteresse)).isEqualTo(StatusMembro.ATIVO)
    }

    @Test
    @DisplayName("Deve retornar ATIVO para membro com 20 anos e 364 dias (1 dia antes de completar 21)")
    fun `deve retornar ATIVO para membro com 20 anos e 364 dias`() {
        val dataInteresse = LocalDate.of(2025, 5, 11)
        val dataNascimento = dataInteresse.minusYears(21).plusDays(1) // ainda 20 anos
        assertThat(membro(dataNascimento).calcularStatus(dataInteresse)).isEqualTo(StatusMembro.ATIVO)
    }

    @Test
    @DisplayName("Deve retornar SENIOR para membro que completa 21 anos exatamente na data de interesse")
    fun `deve retornar SENIOR para membro que completa 21 anos na data de interesse`() {
        val dataInteresse = LocalDate.of(2025, 5, 11)
        val dataNascimento = dataInteresse.minusYears(21) // exatamente 21 anos
        assertThat(membro(dataNascimento).calcularStatus(dataInteresse)).isEqualTo(StatusMembro.SENIOR)
    }

    @Test
    @DisplayName("Deve retornar SENIOR para membro com 50 anos")
    fun `deve retornar SENIOR para membro com 50 anos`() {
        val dataInteresse = LocalDate.of(2025, 5, 11)
        val dataNascimento = LocalDate.of(1975, 5, 11) // 50 anos
        assertThat(membro(dataNascimento).calcularStatus(dataInteresse)).isEqualTo(StatusMembro.SENIOR)
    }

    @Test
    @DisplayName("Deve respeitar dataInteresse histórica — mesmo membro era ATIVO no passado e é SENIOR hoje")
    fun `deve respeitar dataInteresse historica`() {
        // Membro nasceu em 2006-05-11; em 2025-05-11 tem 19 anos (ATIVO); em 2027-05-11 terá 21 (SENIOR)
        val dataNascimento = LocalDate.of(2006, 5, 11)
        val membro = membro(dataNascimento)

        assertThat(membro.calcularStatus(LocalDate.of(2025, 5, 11))).isEqualTo(StatusMembro.ATIVO)
        assertThat(membro.calcularStatus(LocalDate.of(2027, 5, 11))).isEqualTo(StatusMembro.SENIOR)
    }

    @Test
    @DisplayName("Deve usar LocalDate.now() como padrão quando dataInteresse não é informada")
    fun `deve usar LocalDate now como padrao`() {
        // Para garantir determinismo, usamos uma data de nascimento que seja SENIOR em qualquer dia razoável
        val dataNascimento = LocalDate.of(1990, 1, 1) // 35+ anos
        assertThat(membro(dataNascimento).calcularStatus()).isEqualTo(StatusMembro.SENIOR)
    }
}
