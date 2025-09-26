package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.BaseIntegrationTest
import com.demodash.backend.modules.status.infrastructure.web.dto.StatusResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

class StatusControllerIT : BaseIntegrationTest() {
    @Test
    fun `GET para v1_status deve retornar HTTP 200 OK e o status do banco de dados como OK`() {
        val response = restTemplate.getForEntity("/v1/status", StatusResponse::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull()
        assertThat(response.body?.status).isEqualTo("OK")
        assertThat(response.body?.databaseStatus).isEqualTo("OK")
    }
}
