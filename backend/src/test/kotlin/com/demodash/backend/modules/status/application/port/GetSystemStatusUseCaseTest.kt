package com.demodash.backend.modules.status.application.port

import com.demodash.backend.config.AppEnvProperties
import com.demodash.backend.modules.status.application.impl.GetSystemStatusService
import com.demodash.backend.modules.status.domain.model.DatabaseStatus
import com.demodash.backend.modules.status.domain.model.EmailStatus
import com.demodash.backend.modules.status.domain.port.EmailStatusChecker
import com.demodash.backend.modules.status.domain.port.SystemStatusRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import org.springframework.boot.info.BuildProperties
import org.springframework.core.env.Environment
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@ExtendWith(MockitoExtension::class)
class GetSystemStatusUseCaseTest {
    @Mock
    private lateinit var systemStatusRepository: SystemStatusRepository

    @Mock
    private lateinit var emailStatusChecker: EmailStatusChecker

    @Mock
    private lateinit var environment: Environment

    @Mock
    private lateinit var buildProperties: BuildProperties

    @Mock
    private lateinit var appEnvProperties: AppEnvProperties

    companion object {
        private val FAKE_INSTANT = Instant.parse("2025-10-22T17:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
    }

    private val fixedClock = Clock.fixed(FAKE_INSTANT, FAKE_ZONE_ID)

    private lateinit var getStatusUseCase: GetSystemStatusUseCase

    @BeforeEach
    fun setUp() {
        whenever(environment.activeProfiles).thenReturn(arrayOf("test-env"))
        whenever(buildProperties.version).thenReturn("test-version")
        whenever(appEnvProperties.provider).thenReturn("test-provider")

        getStatusUseCase =
            GetSystemStatusService(
                clock = fixedClock,
                systemStatusRepository = systemStatusRepository,
                emailStatusChecker = emailStatusChecker,
                env = environment,
                buildProperties = buildProperties,
                appEnvProperties = appEnvProperties,
            )
    }

    @Test
    fun `deve montar o SystemStatus completo com dados do repositorio e do ambiente`() {
        val dbStatusMock = DatabaseStatus("healthy", 200, 10, 25.0, "15.1")
        val emailStatusMock = EmailStatus("healthy", "smtp", null, null)
        whenever(systemStatusRepository.getDatabaseStatus()).thenReturn(dbStatusMock)
        whenever(emailStatusChecker.getEmailStatus()).thenReturn(emailStatusMock)

        val systemStatus = getStatusUseCase.execute()

        assertThat(systemStatus.updatedAt).isEqualTo(ZonedDateTime.now(fixedClock))

        assertThat(systemStatus.dependencies).satisfies({ dependencies ->
            assertThat(dependencies.database).isEqualTo(dbStatusMock)
            assertThat(dependencies.webserver).satisfies({ webserver ->
                assertThat(webserver.provider).isEqualTo("test-provider")
                assertThat(webserver.environment).isEqualTo("test-env")
                assertThat(webserver.timezone).isEqualTo("UTC")
                assertThat(webserver.version).isEqualTo("test-version")
            })
            assertThat(dependencies.email).isEqualTo(emailStatusMock)
        })
    }
}
