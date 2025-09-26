package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.modules.status.infrastructure.web.dto.StatusResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StatusControllerIT {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `GET para status deve retornar HTTP 200 OK e a resposta correta`() {
        val response = restTemplate.getForEntity("/v1/status", StatusResponse::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull()
        assertThat(response.body?.status).isEqualTo("OK")
        assertThat(response.body?.time).isNotBlank
    }
}
