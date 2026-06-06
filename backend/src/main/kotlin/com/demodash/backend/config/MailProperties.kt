package com.demodash.backend.config

import jakarta.validation.Valid
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "app.mail")
@Validated
data class MailProperties(
    val enabled: Boolean,
    val provider: Provider = Provider.SMTP,
    @field:Email
    val from: String,
    // Nome de exibição do remetente (ex: "DeMoDash"). Opcional — string vazia omite o nome.
    val fromNome: String,
    @field:Valid
    val smtp: SmtpProperties,
    val resend: ResendProperties = ResendProperties(),
) {
    enum class Provider { SMTP, RESEND, SMTP_WITH_HTTP_FALLBACK, LOG }

    // @Email acima valida o formato quando 'from' for preenchido.
    // Este @AssertTrue verifica os campos obrigatórios de acordo com o provider configurado.
    @AssertTrue(
        message =
            "Configuração de email inválida. Quando enabled=true: " +
                "provider=SMTP/SMTP_WITH_HTTP_FALLBACK exige smtp.host, smtp.port > 0, " +
                "e ssl/starttls não podem ser ambos true; " +
                "provider=RESEND/SMTP_WITH_HTTP_FALLBACK exige resend.api-key; " +
                "O campo 'from' é obrigatório em todos os casos.",
    )
    fun isConfigValid(): Boolean {
        if (!enabled) return true
        if (from.isBlank()) return false
        return when (provider) {
            Provider.SMTP -> {
                if (smtp.ssl && smtp.starttls) return false
                smtp.host.isNotBlank() && smtp.port > 0
            }
            Provider.RESEND -> resend.apiKey.isNotBlank()
            Provider.SMTP_WITH_HTTP_FALLBACK -> {
                if (smtp.ssl && smtp.starttls) return false
                smtp.host.isNotBlank() && smtp.port > 0 && resend.apiKey.isNotBlank()
            }
            Provider.LOG -> true
        }
    }
}

data class ResendProperties(
    val apiKey: String = "",
    val endpoint: String = "https://api.resend.com/emails",
)

data class SmtpProperties(
    val host: String,
    val port: Int,
    // username e password usam string vazia como "ausente" (não são nullable).
    // EmailConfig.buildJavaMailSender() faz takeIf { it.isNotBlank() } antes de aplicá-los ao
    // JavaMailSenderImpl, portanto deixar em branco equivale a não autenticar (ex: Mailpit local).
    val username: String,
    val password: String,
    val auth: Boolean,
    val starttls: Boolean,
    // ssl=true → SMTPS implícito (porta 465); starttls=true → STARTTLS explícito (porta 587).
    // Ativar ambos ao mesmo tempo é inválido e é bloqueado por MailProperties.isConfigValid().
    val ssl: Boolean,
)
