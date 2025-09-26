package com.demodash.backend.modules.status.application.impl

import com.demodash.backend.modules.status.infrastructure.persistence.repository.StatusRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@ExtendWith(MockitoExtension::class)
class GetStatusUseCaseImplTest {
    private lateinit var getStatusUseCase: GetStatusUseCaseImpl

    @Mock
    private lateinit var statusRepository: StatusRepository
    private val fixedClock = Clock.fixed(Instant.parse("2025-09-15T12:00:00Z"), ZoneId.of("UTC"))

    @BeforeEach
    fun setUp() {
        getStatusUseCase = GetStatusUseCaseImpl(clock = fixedClock, statusRepository = statusRepository)
    }

    @Test
    fun `deve retornar o status OK com o timestamp correto`() {
        whenever(statusRepository.getDbStatus()).thenReturn("OK")

        val status = getStatusUseCase.execute()

        assertThat(status.status).isEqualTo("OK")
        assertThat(status.timestamp).isEqualTo(ZonedDateTime.now(fixedClock))
        assertThat(status.dbStatus).isEqualTo("OK")

        verify(statusRepository).getDbStatus()
    }
}
