package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.stereotype.Component

/**
 * Centraliza a criação de [JavaMailSenderImpl] a partir de [MailProperties].
 *
 * Cada chamada a [build] retorna uma **nova instância** configurada com o host, porta,
 * credenciais e flags SSL/STARTTLS definidos nas propriedades. Os timeouts são recebidos
 * como parâmetros para permitir que o sender de entrega use janelas mais longas enquanto
 * o probe de conectividade usa janelas curtas (fail-fast).
 */
@Component
class JavaMailSenderFactory(
    private val mailProperties: MailProperties,
) {
    fun build(
        connectionMs: Int,
        readMs: Int,
        writeMs: Int,
    ): JavaMailSenderImpl {
        val smtp = mailProperties.smtp
        val sender = JavaMailSenderImpl()
        sender.host = smtp.host
        sender.port = smtp.port
        if (smtp.username.isNotBlank()) sender.username = smtp.username
        if (smtp.password.isNotBlank()) sender.password = smtp.password
        if (smtp.ssl) sender.protocol = "smtps"
        sender.javaMailProperties.apply {
            put("mail.smtp.auth", smtp.auth.toString())
            put("mail.smtp.starttls.enable", smtp.starttls.toString())
            put("mail.smtp.ssl.enable", smtp.ssl.toString())
            put("mail.smtp.connectiontimeout", connectionMs.toString())
            put("mail.smtp.timeout", readMs.toString())
            put("mail.smtp.writetimeout", writeMs.toString())
            // JavaMail usa namespace mail.smtps.* quando protocol=smtps (porta 465, ssl=true)
            put("mail.smtps.connectiontimeout", connectionMs.toString())
            put("mail.smtps.timeout", readMs.toString())
            put("mail.smtps.writetimeout", writeMs.toString())
        }
        return sender
    }
}
