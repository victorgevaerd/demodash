package com.demodash.backend.modules.status.infrastructure.web.mapper

import com.demodash.backend.modules.status.domain.model.DatabaseStatus
import com.demodash.backend.modules.status.domain.model.DependenciesStatus
import com.demodash.backend.modules.status.domain.model.EmailHttpStatus
import com.demodash.backend.modules.status.domain.model.EmailSmtpStatus
import com.demodash.backend.modules.status.domain.model.EmailStatus
import com.demodash.backend.modules.status.domain.model.SystemStatus
import com.demodash.backend.modules.status.domain.model.WebserverStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mapstruct.factory.Mappers
import java.time.ZonedDateTime

class SystemStatusWebMapperTest {
    private val systemStatusWebMapper = Mappers.getMapper(SystemStatusWebMapper::class.java)

    @Test
    fun `deve mapear corretamente o objeto de dominio para o DTO de resposta`() {
        val updatedAt = ZonedDateTime.now()
        val domainObject =
            SystemStatus(
                updatedAt = updatedAt,
                dependencies =
                    DependenciesStatus(
                        database = DatabaseStatus("healthy", 100, 5, 15.5, "15.0"),
                        webserver =
                            WebserverStatus(
                                "healthy",
                                "test-provider",
                                "test",
                                "test-timezone",
                                "test-version",
                            ),
                        email =
                            EmailStatus(
                                status = "healthy",
                                provider = "smtp_with_http_fallback",
                                smtp = EmailSmtpStatus("healthy", "smtp.test.com", 465, 10.5),
                                http = EmailHttpStatus("configured", "https://api.resend.com/emails"),
                            ),
                    ),
            )

        val responseDto = systemStatusWebMapper.toResponse(domainObject)

        assertThat(responseDto.updatedAt).isEqualTo(updatedAt)

        assertThat(responseDto.dependencies.database.status).isEqualTo("healthy")
        assertThat(responseDto.dependencies.database.maxConnections).isEqualTo(100)
        assertThat(responseDto.dependencies.database.openedConnections).isEqualTo(5)
        assertThat(responseDto.dependencies.database.latency).isEqualTo(15.5)
        assertThat(responseDto.dependencies.database.version).isEqualTo("15.0")

        assertThat(responseDto.dependencies.webserver.status).isEqualTo("healthy")
        assertThat(responseDto.dependencies.webserver.provider).isEqualTo("test-provider")
        assertThat(responseDto.dependencies.webserver.environment).isEqualTo("test")
        assertThat(responseDto.dependencies.webserver.timezone).isEqualTo("test-timezone")
        assertThat(responseDto.dependencies.webserver.version).isEqualTo("test-version")

        val email = responseDto.dependencies.email
        assertThat(email.status).isEqualTo("healthy")
        assertThat(email.provider).isEqualTo("smtp_with_http_fallback")

        val emailSmtp = email.smtp
        assertThat(emailSmtp).isNotNull()
        assertThat(emailSmtp!!.status).isEqualTo("healthy")
        assertThat(emailSmtp.host).isEqualTo("smtp.test.com")
        assertThat(emailSmtp.port).isEqualTo(465)
        assertThat(emailSmtp.latencia).isEqualTo(10.5)

        val emailHttp = email.http
        assertThat(emailHttp).isNotNull()
        assertThat(emailHttp!!.status).isEqualTo("configured")
        assertThat(emailHttp.endpoint).isEqualTo("https://api.resend.com/emails")
    }
}
