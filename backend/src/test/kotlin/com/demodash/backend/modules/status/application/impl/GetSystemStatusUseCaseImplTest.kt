package com.demodash.backend.modules.status.application.impl

import com.demodash.backend.modules.status.domain.model.DatabaseStatus
import com.demodash.backend.modules.status.infrastructure.persistence.repository.StatusRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@ExtendWith(MockitoExtension::class)
class GetSystemStatusUseCaseImplTest {
    @Mock
    private lateinit var statusRepository: StatusRepository

    private val fixedClock = Clock.fixed(Instant.parse("2025-09-30T02:02:23Z"), ZoneId.of("UTC"))

    private lateinit var getStatusUseCase: GetSystemStatusUseCaseImpl

    @BeforeEach
    fun setUp() {
        getStatusUseCase =
            GetSystemStatusUseCaseImpl(
                clock = fixedClock,
                statusRepository = statusRepository,
                provider = "test-provider",
                environment = "test-env",
                timezone = "BR",
                version = "22.15",
            )
    }

    @Test
    fun `deve montar o SystemStatus completo com dados do repositorio e do ambiente`() {
        val dbStatusMock = DatabaseStatus("healthy", 200, 10, 25.0, "15.1")
        whenever(statusRepository.getDatabaseStatus()).thenReturn(dbStatusMock)

        val systemStatus = getStatusUseCase.execute()

        assertThat(systemStatus.updatedAt).isEqualTo(ZonedDateTime.now(fixedClock))

        assertThat(systemStatus.dependencies.database).isEqualTo(dbStatusMock)

        assertThat(systemStatus.dependencies.webserver.provider).isEqualTo("test-provider")
        assertThat(systemStatus.dependencies.webserver.environment).isEqualTo("test-env")
        assertThat(systemStatus.dependencies.webserver.timezone).isEqualTo("BR")
        assertThat(systemStatus.dependencies.webserver.version).isEqualTo("22.15")
    }
}
