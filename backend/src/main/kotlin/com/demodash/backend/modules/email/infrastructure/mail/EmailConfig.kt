package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.javamail.JavaMailSenderImpl

@Configuration
class EmailConfig {
    @Bean
    @ConditionalOnProperty(prefix = "app.mail", name = ["enabled"], havingValue = "true")
    fun emailSender(mailProperties: MailProperties): EmailSender =
        when (mailProperties.provider) {
            MailProperties.Provider.SMTP -> SmtpEmailSender(buildJavaMailSender(mailProperties), mailProperties)
            MailProperties.Provider.RESEND -> ResendHttpEmailSender(mailProperties)
            MailProperties.Provider.LOG -> LogEmailSender()
        }

    @Bean
    @ConditionalOnMissingBean(EmailSender::class)
    fun logEmailSender(): EmailSender = LogEmailSender()

    private fun buildJavaMailSender(mailProperties: MailProperties): JavaMailSenderImpl {
        val sender = JavaMailSenderImpl()
        sender.host = mailProperties.smtp.host
        sender.port = mailProperties.smtp.port
        mailProperties.smtp.username.takeIf { it.isNotBlank() }?.let { sender.username = it }
        mailProperties.smtp.password.takeIf { it.isNotBlank() }?.let { sender.password = it }
        if (mailProperties.smtp.ssl) sender.protocol = "smtps"
        sender.javaMailProperties.apply {
            put("mail.smtp.auth", mailProperties.smtp.auth.toString())
            put("mail.smtp.starttls.enable", mailProperties.smtp.starttls.toString())
            put("mail.smtp.ssl.enable", mailProperties.smtp.ssl.toString())
        }
        return sender
    }
}
