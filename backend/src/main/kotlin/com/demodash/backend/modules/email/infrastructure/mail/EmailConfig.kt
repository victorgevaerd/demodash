package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl

@Configuration
class EmailConfig {
    @Bean
    @ConditionalOnProperty(prefix = "app.mail", name = ["enabled"], havingValue = "true")
    fun javaMailSender(mailProperties: MailProperties): JavaMailSender {
        val sender = JavaMailSenderImpl()
        sender.host = mailProperties.smtp.host
        sender.port = mailProperties.smtp.port
        mailProperties.smtp.username
            .takeIf { it.isNotBlank() }
            ?.let { sender.username = it }
        mailProperties.smtp.password
            .takeIf { it.isNotBlank() }
            ?.let { sender.password = it }
        if (mailProperties.smtp.ssl) sender.protocol = "smtps"
        sender.javaMailProperties.apply {
            put("mail.smtp.auth", mailProperties.smtp.auth.toString())
            put("mail.smtp.starttls.enable", mailProperties.smtp.starttls.toString())
            put("mail.smtp.ssl.enable", mailProperties.smtp.ssl.toString())
        }
        return sender
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.mail", name = ["enabled"], havingValue = "true")
    fun smtpEmailSender(
        javaMailSender: JavaMailSender,
        mailProperties: MailProperties,
    ): EmailSender = SmtpEmailSender(javaMailSender, mailProperties)

    @Bean
    @ConditionalOnMissingBean(EmailSender::class)
    fun logEmailSender(): EmailSender = LogEmailSender()
}
