package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.slf4j.LoggerFactory

class LogEmailSender : EmailSender {
    companion object {
        private val log = LoggerFactory.getLogger(LogEmailSender::class.java)
    }

    override fun send(message: EmailMensagem) {
        // PII-safe: nunca logar o corpo — pode conter token de reset de senha ou outro dado sensível.
        log.warn("email suprimido: para={} assunto={}", message.para, message.assunto)
    }
}
