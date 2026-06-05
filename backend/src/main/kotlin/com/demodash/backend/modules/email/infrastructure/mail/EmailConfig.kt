package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.web.client.RestClient
import java.time.Duration

@Configuration
class EmailConfig {
    @Bean
    @ConditionalOnProperty(prefix = "app.mail", name = ["enabled"], havingValue = "true")
    fun emailSender(mailProperties: MailProperties): EmailSender =
        when (mailProperties.provider) {
            MailProperties.Provider.SMTP -> SmtpEmailSender(buildJavaMailSender(mailProperties), mailProperties)
            MailProperties.Provider.RESEND ->
                ResendHttpEmailSender(mailProperties, buildResendRestClient(mailProperties))
            MailProperties.Provider.SMTP_WITH_HTTP_FALLBACK ->
                SmtpWithFallbackEmailSender(
                    SmtpEmailSender(buildJavaMailSender(mailProperties), mailProperties),
                    ResendHttpEmailSender(mailProperties, buildResendRestClient(mailProperties)),
                )
            MailProperties.Provider.LOG -> LogEmailSender()
        }

    @Bean
    @ConditionalOnMissingBean(EmailSender::class)
    fun logEmailSender(): EmailSender = LogEmailSender()

    private fun buildResendRestClient(mailProperties: MailProperties): RestClient {
        val factory =
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(Duration.ofMillis(EmailTimeouts.CONNECTION_MS.toLong()))
                setReadTimeout(Duration.ofMillis(EmailTimeouts.READ_MS.toLong()))
            }
        return RestClient
            .builder()
            .requestFactory(factory)
            .baseUrl(mailProperties.resend.endpoint)
            .defaultHeader("Authorization", "Bearer ${mailProperties.resend.apiKey}")
            .build()
    }

    private fun buildJavaMailSender(mailProperties: MailProperties): JavaMailSenderImpl {
        val sender = JavaMailSenderImpl()
        sender.host = mailProperties.smtp.host
        sender.port = mailProperties.smtp.port
        if (mailProperties.smtp.username.isNotBlank()) sender.username = mailProperties.smtp.username
        if (mailProperties.smtp.password.isNotBlank()) sender.password = mailProperties.smtp.password
        if (mailProperties.smtp.ssl) sender.protocol = "smtps"
        sender.javaMailProperties.apply {
            put("mail.smtp.auth", mailProperties.smtp.auth.toString())
            put("mail.smtp.starttls.enable", mailProperties.smtp.starttls.toString())
            put("mail.smtp.ssl.enable", mailProperties.smtp.ssl.toString())
            put("mail.smtp.connectiontimeout", EmailTimeouts.CONNECTION_MS.toString())
            put("mail.smtp.timeout", EmailTimeouts.READ_MS.toString())
            put("mail.smtp.writetimeout", EmailTimeouts.WRITE_MS.toString())
            // JavaMail usa namespace mail.smtps.* quando protocol=smtps (porta 465, ssl=true)
            put("mail.smtps.connectiontimeout", EmailTimeouts.CONNECTION_MS.toString())
            put("mail.smtps.timeout", EmailTimeouts.READ_MS.toString())
            put("mail.smtps.writetimeout", EmailTimeouts.WRITE_MS.toString())
        }
        return sender
    }
}
