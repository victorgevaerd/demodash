package com.demodash.backend.common.util

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.slf4j.LoggerFactory
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class MailpitTestClient(
    host: String,
    port: Int,
) {
    companion object {
        private val log = LoggerFactory.getLogger(MailpitTestClient::class.java)
    }

    private val httpClient: HttpClient = HttpClient.newHttpClient()
    private val objectMapper = jacksonObjectMapper()
    private val baseUrl: String = "http://$host:$port"

    fun limparCaixaDeEntrada() {
        val req =
            HttpRequest
                .newBuilder(URI.create("$baseUrl/api/v1/messages"))
                .DELETE()
                .build()
        val resp = httpClient.send(req, HttpResponse.BodyHandlers.discarding())
        if (resp.statusCode() !in 200..299) {
            log.warn("Falha ao limpar caixa do Mailpit: HTTP {}", resp.statusCode())
        }
    }

    fun listarMensagens(): List<MailpitMessage> {
        val req =
            HttpRequest
                .newBuilder(URI.create("$baseUrl/api/v1/messages"))
                .GET()
                .build()
        val resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString())
        check(resp.statusCode() == 200) { "Mailpit GET /api/v1/messages retornou ${resp.statusCode()}" }
        val parsed: MailpitListResponse = objectMapper.readValue(resp.body())
        return parsed.messages
    }

    fun ultimaMensagem(): MailpitMessage? = listarMensagens().firstOrNull()

    fun aguardarUltimaMensagem(timeoutMs: Long = 15_000): MailpitMessage? {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val msg = ultimaMensagem()
            if (msg != null) return msg
            Thread.sleep(200)
        }
        return null
    }

    fun aguardarMensagemPara(
        emailDestino: String,
        timeoutMs: Long = 15_000,
    ): MailpitMessage? {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val msg = listarMensagens().firstOrNull { m -> m.destinatarios.any { it.address == emailDestino } }
            if (msg != null) return msg
            Thread.sleep(200)
        }
        return null
    }

    fun buscarMensagem(id: String): MailpitMessageDetail {
        val req =
            HttpRequest
                .newBuilder(URI.create("$baseUrl/api/v1/message/$id"))
                .GET()
                .build()
        val resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString())
        check(resp.statusCode() == 200) { "Mailpit GET /api/v1/message/$id retornou ${resp.statusCode()}" }
        return objectMapper.readValue(resp.body())
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class MailpitMessageDetail(
        @JsonProperty("ID") val id: String,
        @JsonProperty("Text") val text: String = "",
    )

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class MailpitListResponse(
        val messages: List<MailpitMessage> = emptyList(),
    )

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class MailpitMessage(
        @JsonProperty("ID") val id: String,
        @JsonProperty("Subject") val assunto: String,
        @JsonProperty("From") val remetente: MailpitAddress = MailpitAddress("", ""),
        @JsonProperty("To") val destinatarios: List<MailpitAddress> = emptyList(),
        @JsonProperty("Snippet") val corpo: String = "",
    ) {
        fun remetentePrincipal(): String = remetente.address

        fun paraPrincipal(): String = destinatarios.first().address
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class MailpitAddress(
        @JsonProperty("Address") val address: String,
        @JsonProperty("Name") val name: String = "",
    )
}
