package com.demodash.backend.modules.status.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.config.MailProperties.Provider
import com.demodash.backend.modules.email.infrastructure.mail.EmailTimeouts
import com.demodash.backend.modules.email.infrastructure.mail.JavaMailSenderFactory
import com.demodash.backend.modules.status.domain.model.EmailHttpStatus
import com.demodash.backend.modules.status.domain.model.EmailSmtpStatus
import com.demodash.backend.modules.status.domain.model.EmailStatus
import com.demodash.backend.modules.status.domain.port.EmailStatusChecker
import org.springframework.stereotype.Component
import kotlin.system.measureNanoTime

@Component
class EmailStatusAdapter(
    private val mailProperties: MailProperties,
    private val javaMailSenderFactory: JavaMailSenderFactory,
) : EmailStatusChecker {
    override fun getEmailStatus(): EmailStatus {
        if (!mailProperties.enabled) return disabled()
        return when (mailProperties.provider) {
            Provider.LOG -> disabled()
            Provider.RESEND ->
                EmailStatus(
                    status = "configured",
                    provider = "resend",
                    smtp = null,
                    http = EmailHttpStatus("configured", mailProperties.resend.endpoint),
                )
            Provider.SMTP -> {
                val smtp = probeSmtp()
                EmailStatus(status = smtp.status, provider = "smtp", smtp = smtp, http = null)
            }
            Provider.SMTP_WITH_HTTP_FALLBACK -> {
                val smtp = probeSmtp()
                val http = EmailHttpStatus("configured", mailProperties.resend.endpoint)
                EmailStatus(
                    status = smtp.status,
                    provider = "smtp_with_http_fallback",
                    smtp = smtp,
                    http = http,
                )
            }
        }
    }

    private fun disabled() =
        EmailStatus(
            status = "disabled",
            provider = mailProperties.provider.name.lowercase(),
            smtp = null,
            http = null,
        )

    // See #52 — sem cache: cada chamada ao /status abre uma conexão SMTP real.
    // Adicionar expireAfterWrite ao substituir ConcurrentHashMap por Caffeine nessa issue.
    private fun probeSmtp(): EmailSmtpStatus {
        val host = mailProperties.smtp.host
        val port = mailProperties.smtp.port
        // Timeouts curtos (fail-fast): ambientes sem saída SMTP (ex.: Render free tier)
        // não bloqueiam o health check por mais de ~3 s.
        val sender =
            javaMailSenderFactory.build(
                connectionMs = EmailTimeouts.PROBE_CONNECTION_MS,
                readMs = EmailTimeouts.PROBE_READ_MS,
                writeMs = EmailTimeouts.PROBE_READ_MS,
            )
        return try {
            val nanos = measureNanoTime { sender.testConnection() }
            val latencia = nanos / 1_000_000.0
            EmailSmtpStatus("healthy", host, port, latencia)
        } catch (_: Exception) {
            EmailSmtpStatus("unhealthy", host, port, null)
        }
    }
}
