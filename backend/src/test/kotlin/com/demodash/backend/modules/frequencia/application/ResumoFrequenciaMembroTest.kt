package com.demodash.backend.modules.frequencia.application

import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("ResumoFrequenciaMembro.calcularPercentual")
class ResumoFrequenciaMembroTest {
    @Nested
    @DisplayName("Cálculo de percentual")
    inner class CalculoPercentual {
        @Test
        @DisplayName("Deve retornar 0.0 quando totalRegistros é zero (sem divisão por zero)")
        fun `deve retornar 0_0 quando totalRegistros e zero`() {
            val resultado =
                ResumoFrequenciaMembro.calcularPercentual(
                    totalPresencas = 0L,
                    totalRegistros = 0L,
                )
            assertThat(resultado).isEqualTo(0.0)
        }

        @Test
        @DisplayName("Deve retornar 1.0 quando todas as presenças foram registradas")
        fun `deve retornar 1_0 quando todas as presencas foram registradas`() {
            val resultado =
                ResumoFrequenciaMembro.calcularPercentual(
                    totalPresencas = 5L,
                    totalRegistros = 5L,
                )
            assertThat(resultado).isEqualTo(1.0)
        }

        @Test
        @DisplayName("Deve calcular percentual corretamente para 3 de 4 presenças")
        fun `deve calcular percentual corretamente para 3 de 4 presencas`() {
            val resultado =
                ResumoFrequenciaMembro.calcularPercentual(
                    totalPresencas = 3L,
                    totalRegistros = 4L,
                )
            assertThat(resultado).isCloseTo(0.75, within(0.001))
        }

        @Test
        @DisplayName("Deve retornar 0.0 quando nenhuma presença foi registrada")
        fun `deve retornar 0_0 quando nenhuma presenca foi registrada`() {
            val resultado =
                ResumoFrequenciaMembro.calcularPercentual(
                    totalPresencas = 0L,
                    totalRegistros = 10L,
                )
            assertThat(resultado).isEqualTo(0.0)
        }
    }
}
