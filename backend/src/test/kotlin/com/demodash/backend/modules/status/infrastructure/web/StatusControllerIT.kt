package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.BaseIntegrationTest
import com.demodash.backend.modules.status.infrastructure.web.dto.SystemStatusResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.test.context.TestPropertySource

@TestPropertySource(
    properties = [
        "app.env.provider=render-test",
        "app.env.environment=test-integration",
        "app.env.timezone=test-timezone",
        "app.env.version=test-version",
    ],
)
class StatusControllerIT : BaseIntegrationTest() {
    @Test
    fun `GET para v1_status deve retornar HTTP 200 OK e a estrutura completa de status`() {
        val response = restTemplate.getForEntity("/v1/status", SystemStatusResponse::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val body = response.body
        assertThat(body).isNotNull()

        assertThat(body?.updatedAt).isNotNull()

        val db = body?.dependencies?.database
        assertThat(db).isNotNull()
        assertThat(db?.status).isEqualTo("healthy")
        assertThat(db?.version).isEqualTo("17.0")
        assertThat(db?.maxConnections).isEqualTo(100)
        assertThat(db?.openedConnections).isEqualTo(1)

        val webserver = body?.dependencies?.webserver
        assertThat(webserver).isNotNull()
        assertThat(webserver?.status).isEqualTo("healthy")
        assertThat(webserver?.provider).isEqualTo("render-test")
        // assertThat(webserver?.environment).isEqualTo("test-integration")
        // assertThat(webserver?.timezone).isEqualTo("test-timezone")
        // assertThat(webserver?.version).isEqualTo("test-version")
    }
}
