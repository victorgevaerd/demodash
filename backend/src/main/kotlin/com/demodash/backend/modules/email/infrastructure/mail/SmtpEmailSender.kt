package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.slf4j.LoggerFactory
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper

class SmtpEmailSender(
    private val mailSender: JavaMailSender,
    private val mailProperties: MailProperties,
) : EmailSender {
    companion object {
        private val log = LoggerFactory.getLogger(SmtpEmailSender::class.java)
    }

    override fun send(message: EmailMensagem) {
        val mimeMessage = mailSender.createMimeMessage()
        val helper = MimeMessageHelper(mimeMessage, "UTF-8")
        if (mailProperties.fromNome.isNotBlank()) {
            helper.setFrom(mailProperties.from, mailProperties.fromNome)
        } else {
            helper.setFrom(mailProperties.from)
        }
        helper.setTo(message.para)
        helper.setSubject(message.assunto)
        helper.setText(message.corpo)
        mailSender.send(mimeMessage)
        log.debug("Email enviado: para={} assunto={}", message.para, message.assunto)
    }
}
