package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.slf4j.LoggerFactory

class SmtpWithFallbackEmailSender(
    private val smtpSender: SmtpEmailSender,
    private val httpSender: ResendHttpEmailSender,
) : EmailSender {
    companion object {
        private val log = LoggerFactory.getLogger(SmtpWithFallbackEmailSender::class.java)
    }

    override fun send(message: EmailMensagem) {
        try {
            smtpSender.send(message)
        } catch (e: Exception) {
            log.warn(
                "SMTP falhou ({}: {}), usando fallback HTTP Resend: para={} assunto={}",
                e.javaClass.simpleName,
                e.message,
                message.para,
                message.assunto,
            )
            httpSender.send(message)
        }
    }
}
