package com.demodash.backend.modules.status.application.impl

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class GetStatusUseCaseImplTest {

    private val fixedClock = Clock.fixed(Instant.parse("2025-09-15T12:00:00Z"), ZoneId.of("UTC"))
    private val getStatusUseCase = GetStatusUseCaseImpl(clock = fixedClock)

    @Test
    fun `deve retornar o status OK com o timestamp correto`() {
        val status = getStatusUseCase.execute()

        assertThat(status.status).isEqualTo("OK")
        assertThat(status.timestamp).isEqualTo(ZonedDateTime.now(fixedClock))
    }
}
