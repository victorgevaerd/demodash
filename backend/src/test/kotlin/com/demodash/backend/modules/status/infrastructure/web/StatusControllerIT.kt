package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.BaseIntegrationTest
import com.demodash.backend.modules.status.infrastructure.web.dto.SystemStatusResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.boot.info.BuildProperties
import org.springframework.http.HttpStatus
import org.springframework.test.context.bean.override.mockito.MockitoBean
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class StatusControllerIT : BaseIntegrationTest() {
    @MockitoBean
    private lateinit var mockBuildProperties: BuildProperties

    @MockitoBean
    private lateinit var clock: Clock

    companion object {
        private val FAKE_INSTANT = Instant.parse("2025-10-22T17:00:00Z")
        private val FAKE_ZONE_ID = ZoneId.of("UTC")
    }

    @BeforeEach
    fun setupMocks() {
        whenever(mockBuildProperties.version).thenReturn("test-version")
        whenever(clock.instant()).thenReturn(FAKE_INSTANT)
        whenever(clock.zone).thenReturn(FAKE_ZONE_ID)
    }

    @Test
    fun `GET para v1_status deve retornar HTTP 200 OK e a estrutura completa de status`() {
        val response = restTemplate.getForEntity("/v1/health/status", SystemStatusResponse::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val body = response.body
        assertThat(body).isNotNull()

        assertThat(body?.updatedAt).isEqualTo(FAKE_INSTANT.atZone(FAKE_ZONE_ID))

        val db = body?.dependencies?.database
        assertThat(db).isNotNull()
        assertThat(db?.status).isEqualTo("healthy")
        assertThat(db?.version).isEqualTo("17.0")
        assertThat(db?.maxConnections).isGreaterThan(0)
        assertThat(db?.openedConnections).isGreaterThanOrEqualTo(0)
        assertThat(db?.openedConnections).isLessThanOrEqualTo(db?.maxConnections)

        val webserver = body?.dependencies?.webserver
        assertThat(webserver).isNotNull()
        assertThat(webserver?.status).isEqualTo("healthy")
        assertThat(webserver?.provider).isEqualTo("provider-test")
        assertThat(webserver?.environment?.split(", ")).contains("integration-test")
        assertThat(webserver?.timezone).isEqualTo("UTC")
        assertThat(webserver?.version).isEqualTo("test-version")
    }
}
