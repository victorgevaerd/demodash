package com.demodash.backend.modules.email.application

import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service

@Service
class EmailDispatcher(
    private val emailSender: EmailSender,
) {
    private val log = LoggerFactory.getLogger(EmailDispatcher::class.java)

    @Async("mailExecutor")
    fun dispatch(message: EmailMensagem) {
        try {
            emailSender.send(message)
        } catch (e: Exception) {
            log.error("Falha ao enviar email (fire-and-forget): para={} assunto={}", message.para, message.assunto, e)
        }
    }
}
