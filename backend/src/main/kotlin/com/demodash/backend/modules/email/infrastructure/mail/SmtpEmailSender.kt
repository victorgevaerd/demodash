package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.slf4j.LoggerFactory
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.scheduling.annotation.Async

class SmtpEmailSender(
    private val mailSender: JavaMailSender,
    private val mailProperties: MailProperties,
) : EmailSender {
    companion object {
        private val log = LoggerFactory.getLogger(SmtpEmailSender::class.java)
    }

    @Async("mailExecutor")
    override fun send(message: EmailMensagem) {
        val mail =
            SimpleMailMessage().apply {
                from = mailProperties.from
                setTo(message.para)
                subject = message.assunto
                text = message.corpo
            }
        try {
            mailSender.send(mail)
        } catch (e: Exception) {
            log.error("Falha ao enviar email: para={} assunto={}", message.para, message.assunto, e)
            return
        }
        log.debug("Email enviado: para={} assunto={}", message.para, message.assunto)
    }
}
