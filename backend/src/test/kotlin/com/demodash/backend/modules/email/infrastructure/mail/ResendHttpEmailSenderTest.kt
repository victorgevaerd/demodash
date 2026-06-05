package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.config.ResendProperties
import com.demodash.backend.config.SmtpProperties
import com.demodash.backend.modules.email.domain.exception.EmailEnvioException
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.header
import org.springframework.test.web.client.match.MockRestRequestMatchers.method
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withException
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import java.io.IOException

@DisplayName("ResendHttpEmailSender")
class ResendHttpEmailSenderTest {
    private lateinit var mockServer: MockRestServiceServer
    private lateinit var sender: ResendHttpEmailSender

    private val mensagem = EmailMensagem(para = "dest@test.com", assunto = "Assunto", corpo = "Corpo")

    @BeforeEach
    fun setUp() {
        val builder =
            RestClient
                .builder()
                .baseUrl("https://api.resend.com/emails")
                .defaultHeader("Authorization", "Bearer re_test_key")
        mockServer = MockRestServiceServer.bindTo(builder).build()
        sender = ResendHttpEmailSender(buildTestMailProperties(), builder.build())
    }

    @Test
    @DisplayName("Envio bem-sucedido — sem exceção")
    fun `envio bem sucedido sem excecao`() {
        mockServer
            .expect(requestTo("https://api.resend.com/emails"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header("Authorization", "Bearer re_test_key"))
            .andRespond(withSuccess())

        assertDoesNotThrow { sender.send(mensagem) }
        mockServer.verify()
    }

    @Test
    @DisplayName("Erro HTTP do Resend lança EmailEnvioException")
    fun `erro http do resend lanca EmailEnvioException`() {
        mockServer
            .expect(requestTo("https://api.resend.com/emails"))
            .andRespond(
                withStatus(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body("{\"error\":\"invalid_from\"}")
                    .contentType(MediaType.APPLICATION_JSON),
            )

        assertThrows<EmailEnvioException> { sender.send(mensagem) }
    }

    @Test
    @DisplayName("Falha de conexão lança EmailEnvioException")
    fun `falha de conexao lanca EmailEnvioException`() {
        mockServer
            .expect(requestTo("https://api.resend.com/emails"))
            .andRespond(withException(IOException("Connection refused")))

        assertThrows<EmailEnvioException> { sender.send(mensagem) }
    }

    private fun buildTestMailProperties() =
        MailProperties(
            enabled = true,
            provider = MailProperties.Provider.RESEND,
            from = "noreply@test.com",
            fromNome = "DeMoDash Test",
            smtp =
                SmtpProperties(
                    host = "smtp.test.com",
                    port = 587,
                    username = "",
                    password = "",
                    auth = false,
                    starttls = false,
                    ssl = false,
                ),
            resend = ResendProperties(apiKey = "re_test_key", endpoint = "https://api.resend.com/emails"),
        )
}
