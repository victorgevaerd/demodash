package com.demodash.backend.modules.membro.domain

import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.modules.membro.domain.model.Membro
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@DisplayName("Membro.create — validação cross-field de datas")
class MembroCreateTest {
    private val hoje = LocalDate.of(2025, 6, 6)
    private val clock = Clock.fixed(Instant.parse("2025-06-06T12:00:00Z"), ZoneId.of("UTC"))

    private val nascimentoValido = hoje.minusYears(18) // 18 anos atrás
    private val iniciacaoValida = hoje.minusYears(2) // 2 anos atrás (posterior ao nascimento)
    private val elevacaoValida = hoje.minusYears(1) // 1 ano atrás (posterior à iniciação)

    private fun criar(
        dataNascimento: LocalDate = nascimentoValido,
        dataIniciacao: LocalDate = iniciacaoValida,
        dataElevacao: LocalDate? = null,
    ) = Membro.create(
        email = "teste@demodash.com",
        nome = "Membro Teste",
        idDeMolay = "12345",
        dataNascimento = dataNascimento,
        dataIniciacao = dataIniciacao,
        dataElevacao = dataElevacao,
        clock = clock,
    )

    @Test
    @DisplayName("Deve criar membro com datas válidas (sem elevação)")
    fun `deve criar membro com datas validas sem elevacao`() {
        val membro = criar()
        assertThat(membro.dataNascimento).isEqualTo(nascimentoValido)
        assertThat(membro.dataIniciacao).isEqualTo(iniciacaoValida)
        assertThat(membro.dataElevacao).isNull()
    }

    @Test
    @DisplayName("Deve criar membro com datas válidas incluindo elevação")
    fun `deve criar membro com datas validas incluindo elevacao`() {
        val membro = criar(dataElevacao = elevacaoValida)
        assertThat(membro.dataElevacao).isEqualTo(elevacaoValida)
    }

    @Test
    @DisplayName("Deve rejeitar dataNascimento igual a hoje")
    fun `deve rejeitar dataNascimento igual a hoje`() {
        assertThatThrownBy { criar(dataNascimento = hoje) }
            .isInstanceOf(ValidacaoException::class.java)
            .extracting("details")
            .satisfies({ details ->
                @Suppress("UNCHECKED_CAST")
                val map = details as Map<String, String>
                assertThat(map).containsKey("dataNascimento")
            })
    }

    @Test
    @DisplayName("Deve rejeitar dataNascimento no futuro")
    fun `deve rejeitar dataNascimento no futuro`() {
        assertThatThrownBy { criar(dataNascimento = hoje.plusDays(1)) }
            .isInstanceOf(ValidacaoException::class.java)
    }

    @Test
    @DisplayName("Deve rejeitar dataIniciacao igual a dataNascimento")
    fun `deve rejeitar dataIniciacao igual a dataNascimento`() {
        assertThatThrownBy {
            criar(
                dataNascimento = nascimentoValido,
                dataIniciacao = nascimentoValido,
            )
        }
            .isInstanceOf(ValidacaoException::class.java)
            .extracting("details")
            .satisfies({ details ->
                @Suppress("UNCHECKED_CAST")
                val map = details as Map<String, String>
                assertThat(map).containsKey("dataIniciacao")
            })
    }

    @Test
    @DisplayName("Deve rejeitar dataIniciacao anterior a dataNascimento")
    fun `deve rejeitar dataIniciacao anterior a dataNascimento`() {
        assertThatThrownBy {
            criar(
                dataNascimento = nascimentoValido,
                dataIniciacao = nascimentoValido.minusDays(1),
            )
        }
            .isInstanceOf(ValidacaoException::class.java)
    }

    @Test
    @DisplayName("Deve rejeitar dataElevacao igual a dataIniciacao")
    fun `deve rejeitar dataElevacao igual a dataIniciacao`() {
        assertThatThrownBy {
            criar(dataElevacao = iniciacaoValida)
        }
            .isInstanceOf(ValidacaoException::class.java)
            .extracting("details")
            .satisfies({ details ->
                @Suppress("UNCHECKED_CAST")
                val map = details as Map<String, String>
                assertThat(map).containsKey("dataElevacao")
            })
    }

    @Test
    @DisplayName("Deve rejeitar dataElevacao anterior a dataIniciacao")
    fun `deve rejeitar dataElevacao anterior a dataIniciacao`() {
        assertThatThrownBy {
            criar(dataElevacao = iniciacaoValida.minusDays(1))
        }
            .isInstanceOf(ValidacaoException::class.java)
    }

    @Test
    @DisplayName("Deve acumular múltiplos erros de data no mesmo details")
    fun `deve acumular multiplos erros de data`() {
        // dataNascimento = hoje (inválido), dataIniciacao = antes do nascimento (inválido)
        assertThatThrownBy {
            criar(
                dataNascimento = hoje,
                dataIniciacao = hoje.minusDays(1),
            )
        }
            .isInstanceOf(ValidacaoException::class.java)
            .extracting("details")
            .satisfies({ details ->
                @Suppress("UNCHECKED_CAST")
                val map = details as Map<String, String>
                assertThat(map).containsKeys("dataNascimento", "dataIniciacao")
            })
    }
}
