package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient
import java.time.Duration

@Configuration
class EmailConfig {
    @Bean
    @ConditionalOnProperty(prefix = "app.mail", name = ["enabled"], havingValue = "true")
    fun emailSender(
        mailProperties: MailProperties,
        javaMailSenderFactory: JavaMailSenderFactory,
    ): EmailSender =
        when (mailProperties.provider) {
            MailProperties.Provider.SMTP ->
                SmtpEmailSender(
                    javaMailSenderFactory.build(
                        connectionMs = EmailTimeouts.CONNECTION_MS,
                        readMs = EmailTimeouts.READ_MS,
                        writeMs = EmailTimeouts.WRITE_MS,
                    ),
                    mailProperties,
                )
            MailProperties.Provider.RESEND ->
                ResendHttpEmailSender(mailProperties, buildResendRestClient(mailProperties))
            MailProperties.Provider.SMTP_WITH_HTTP_FALLBACK ->
                SmtpWithFallbackEmailSender(
                    SmtpEmailSender(
                        javaMailSenderFactory.build(
                            connectionMs = EmailTimeouts.CONNECTION_MS,
                            readMs = EmailTimeouts.READ_MS,
                            writeMs = EmailTimeouts.WRITE_MS,
                        ),
                        mailProperties,
                    ),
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
}
