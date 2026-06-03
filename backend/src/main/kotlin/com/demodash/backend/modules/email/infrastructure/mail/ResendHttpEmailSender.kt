package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.MailProperties
import com.demodash.backend.modules.email.domain.exception.EmailEnvioException
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import java.time.Duration

class ResendHttpEmailSender(
    private val mailProperties: MailProperties,
) : EmailSender {
    companion object {
        private val log = LoggerFactory.getLogger(ResendHttpEmailSender::class.java)
    }

    private val restClient: RestClient = buildRestClient()

    private fun buildRestClient(): RestClient {
        val factory =
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(Duration.ofMillis(EmailTimeouts.CONNECTION_MS.toLong()))
                setReadTimeout(Duration.ofMillis(EmailTimeouts.READ_MS.toLong()))
            }
        return RestClient
            .builder()
            .requestFactory(factory)
            .baseUrl(mailProperties.resend.endpoint)
            .defaultHeader("Authorization", "Bearer ${mailProperties.resend.apiKey}")
            .build()
    }

    override fun send(message: EmailMensagem) {
        val from =
            if (mailProperties.fromNome.isNotBlank()) {
                "${mailProperties.fromNome} <${mailProperties.from}>"
            } else {
                mailProperties.from
            }

        val body =
            mapOf(
                "from" to from,
                "to" to listOf(message.para),
                "subject" to message.assunto,
                "text" to message.corpo,
            )

        try {
            restClient
                .post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity()
            log.debug("Email enviado via Resend: para={} assunto={}", message.para, message.assunto)
        } catch (e: RestClientResponseException) {
            log.error(
                "Resend retornou erro HTTP {}: para={} assunto={}",
                e.statusCode,
                message.para,
                message.assunto,
                e,
            )
            throw EmailEnvioException("Falha ao enviar email via Resend: HTTP ${e.statusCode}")
        } catch (e: RestClientException) {
            log.error("Falha de conexão com Resend: para={} assunto={}", message.para, message.assunto, e)
            throw EmailEnvioException("Falha ao conectar com o serviço de email: ${e.message}")
        }
    }
}
