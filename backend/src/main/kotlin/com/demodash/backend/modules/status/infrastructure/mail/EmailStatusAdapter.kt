package com.demodash.backend.modules.status.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.config.MailProperties.Provider
import com.demodash.backend.modules.email.infrastructure.mail.EmailTimeouts
import com.demodash.backend.modules.status.domain.model.EmailHttpStatus
import com.demodash.backend.modules.status.domain.model.EmailSmtpStatus
import com.demodash.backend.modules.status.domain.model.EmailStatus
import com.demodash.backend.modules.status.domain.port.EmailStatusChecker
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.stereotype.Component
import kotlin.system.measureNanoTime

@Component
class EmailStatusAdapter(
    private val mailProperties: MailProperties,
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
        val javaMailSender =
            JavaMailSenderImpl().also { s ->
                s.host = host
                s.port = port
                s.javaMailProperties["mail.smtp.connectiontimeout"] = EmailTimeouts.CONNECTION_MS.toString()
            }
        return try {
            val nanos = measureNanoTime { javaMailSender.testConnection() }
            val latencia = nanos / 1_000_000.0
            EmailSmtpStatus("healthy", host, port, latencia)
        } catch (_: Exception) {
            EmailSmtpStatus("unhealthy", host, port, null)
        }
    }
}
