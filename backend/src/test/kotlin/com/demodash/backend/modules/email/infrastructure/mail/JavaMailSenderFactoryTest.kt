package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.config.ResendProperties
import com.demodash.backend.config.SmtpProperties
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("JavaMailSenderFactory")
class JavaMailSenderFactoryTest {
    private val factory = JavaMailSenderFactory(buildSmtpMailProperties())

    @Nested
    @DisplayName("build()")
    inner class Build {
        @Test
        @DisplayName("aplica host e porta das propriedades SMTP")
        fun `aplica host e porta`() {
            val sender = factory.build(connectionMs = 1000, readMs = 2000, writeMs = 3000)

            assertThat(sender.host).isEqualTo("smtp.test.com")
            assertThat(sender.port).isEqualTo(587)
        }

        @Test
        @DisplayName("aplica timeouts passados como parâmetro")
        fun `aplica timeouts dos parametros`() {
            val sender = factory.build(connectionMs = 3_000, readMs = 5_000, writeMs = 7_000)

            assertThat(sender.javaMailProperties["mail.smtp.connectiontimeout"]).isEqualTo("3000")
            assertThat(sender.javaMailProperties["mail.smtp.timeout"]).isEqualTo("5000")
            assertThat(sender.javaMailProperties["mail.smtp.writetimeout"]).isEqualTo("7000")
        }

        @Test
        @DisplayName("aplica timeouts ao namespace mail.smtps quando ssl=true")
        fun `aplica timeouts ao namespace smtps`() {
            val sslFactory = JavaMailSenderFactory(buildSslMailProperties())
            val sender = sslFactory.build(connectionMs = 3_000, readMs = 5_000, writeMs = 7_000)

            assertThat(sender.javaMailProperties["mail.smtps.connectiontimeout"]).isEqualTo("3000")
            assertThat(sender.javaMailProperties["mail.smtps.timeout"]).isEqualTo("5000")
            assertThat(sender.javaMailProperties["mail.smtps.writetimeout"]).isEqualTo("7000")
        }

        @Test
        @DisplayName("retorna instâncias independentes a cada chamada")
        fun `retorna instancias independentes`() {
            val sender1 = factory.build(connectionMs = 1000, readMs = 1000, writeMs = 1000)
            val sender2 = factory.build(connectionMs = 2000, readMs = 2000, writeMs = 2000)

            assertThat(sender1).isNotSameAs(sender2)
            assertThat(sender1.javaMailProperties["mail.smtp.connectiontimeout"]).isEqualTo("1000")
            assertThat(sender2.javaMailProperties["mail.smtp.connectiontimeout"]).isEqualTo("2000")
        }

        @Test
        @DisplayName("não define username quando em branco")
        fun `nao define username quando em branco`() {
            val sender = factory.build(connectionMs = 1000, readMs = 1000, writeMs = 1000)

            assertThat(sender.username).isNull()
        }

        @Test
        @DisplayName("define username quando preenchido")
        fun `define username quando preenchido`() {
            val factoryComCredenciais =
                JavaMailSenderFactory(
                    buildSmtpMailProperties(username = "usuario@smtp.test.com", password = "senha123"),
                )
            val sender = factoryComCredenciais.build(connectionMs = 1000, readMs = 1000, writeMs = 1000)

            assertThat(sender.username).isEqualTo("usuario@smtp.test.com")
        }

        @Test
        @DisplayName("usa protocol smtps quando ssl=true")
        fun `usa protocol smtps quando ssl true`() {
            val sslFactory = JavaMailSenderFactory(buildSslMailProperties())
            val sender = sslFactory.build(connectionMs = 1000, readMs = 1000, writeMs = 1000)

            assertThat(sender.protocol).isEqualTo("smtps")
        }
    }

    @Nested
    @DisplayName("PROBE timeouts — constantes de EmailTimeouts")
    inner class ProbeTimeouts {
        @Test
        @DisplayName("PROBE_CONNECTION_MS e PROBE_READ_MS são menores que CONNECTION_MS e READ_MS")
        fun `probe timeouts menores que delivery timeouts`() {
            assertThat(EmailTimeouts.PROBE_CONNECTION_MS).isLessThan(EmailTimeouts.CONNECTION_MS)
            assertThat(EmailTimeouts.PROBE_READ_MS).isLessThan(EmailTimeouts.READ_MS)
        }
    }

    private fun buildSmtpMailProperties(
        username: String = "",
        password: String = "",
    ) = MailProperties(
        enabled = true,
        provider = MailProperties.Provider.SMTP,
        from = "noreply@test.com",
        fromNome = "Test",
        smtp =
            SmtpProperties(
                host = "smtp.test.com",
                port = 587,
                username = username,
                password = password,
                auth = true,
                starttls = true,
                ssl = false,
            ),
        resend = ResendProperties(),
    )

    private fun buildSslMailProperties() =
        MailProperties(
            enabled = true,
            provider = MailProperties.Provider.SMTP,
            from = "noreply@test.com",
            fromNome = "Test",
            smtp =
                SmtpProperties(
                    host = "smtp.test.com",
                    port = 465,
                    username = "",
                    password = "",
                    auth = true,
                    starttls = false,
                    ssl = true,
                ),
            resend = ResendProperties(),
        )
}
