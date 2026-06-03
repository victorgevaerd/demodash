package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.modules.email.domain.exception.EmailEnvioException
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
@DisplayName("SmtpWithFallbackEmailSender")
class SmtpWithFallbackEmailSenderTest {
    @Mock private lateinit var smtpSender: SmtpEmailSender

    @Mock private lateinit var httpSender: ResendHttpEmailSender

    private lateinit var sender: SmtpWithFallbackEmailSender

    private val mensagem = EmailMensagem(para = "dest@test.com", assunto = "Assunto", corpo = "Corpo")

    @BeforeEach
    fun setUp() {
        sender = SmtpWithFallbackEmailSender(smtpSender, httpSender)
    }

    @Test
    @DisplayName("SMTP bem-sucedido — HTTP nunca é chamado")
    fun `smtp ok nao usa fallback`() {
        sender.send(mensagem)

        verify(smtpSender).send(mensagem)
        verify(httpSender, never()).send(any())
    }

    @Test
    @DisplayName("SMTP falha — usa fallback HTTP")
    fun `smtp falha usa fallback http`() {
        whenever(smtpSender.send(any())).thenThrow(RuntimeException("Connection timed out"))

        sender.send(mensagem)

        verify(smtpSender).send(mensagem)
        verify(httpSender).send(mensagem)
    }

    @Test
    @DisplayName("SMTP e HTTP falham — exceção do HTTP propaga")
    fun `smtp e http falham propaga excecao`() {
        whenever(smtpSender.send(any())).thenThrow(RuntimeException("SMTP indisponível"))
        whenever(httpSender.send(any())).thenThrow(EmailEnvioException("Resend indisponível"))

        assertThrows<EmailEnvioException> { sender.send(mensagem) }

        verify(smtpSender).send(mensagem)
        verify(httpSender).send(mensagem)
    }
}
