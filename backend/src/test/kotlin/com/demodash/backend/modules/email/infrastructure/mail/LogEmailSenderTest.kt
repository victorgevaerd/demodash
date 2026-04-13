package com.demodash.backend.modules.email.infrastructure.mail

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory

class LogEmailSenderTest {
    @Test
    fun `deve registrar WARN sem vazar o corpo da mensagem`() {
        val logger = LoggerFactory.getLogger(LogEmailSender::class.java) as Logger
        val appender = ListAppender<ILoggingEvent>().apply { start() }
        logger.addAppender(appender)

        try {
            LogEmailSender().send(
                EmailMensagem(
                    para = "alice@demodash.test",
                    assunto = "Assunto sensível",
                    corpo = "token-secreto-abc123",
                ),
            )

            assertThat(appender.list).hasSize(1)
            val evento = appender.list.first()
            assertThat(evento.level).isEqualTo(Level.WARN)
            assertThat(evento.formattedMessage)
                .contains("email suprimido")
                .contains("alice@demodash.test")
                .contains("Assunto sensível")
                .doesNotContain("token-secreto-abc123")
        } finally {
            logger.detachAppender(appender)
        }
    }
}
