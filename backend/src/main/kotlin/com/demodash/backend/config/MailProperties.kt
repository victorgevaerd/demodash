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
    @field:Email
    val from: String,
    @field:Valid
    val smtp: SmtpProperties,
) {
    // @Email acima valida o formato quando 'from' for preenchido.
    // Este @AssertTrue só verifica a presença dos campos obrigatórios quando enabled=true.
    @AssertTrue(
        message =
            "Quando app.mail.enabled=true, os campos app.mail.from, " +
                "app.mail.smtp.host e app.mail.smtp.port (> 0) são obrigatórios.",
    )
    fun isConfigValid(): Boolean {
        if (!enabled) return true
        return from.isNotBlank() && smtp.host.isNotBlank() && smtp.port > 0
    }
}

data class SmtpProperties(
    val host: String,
    val port: Int,
    // username e password usam string vazia como "ausente" (não são nullable).
    // EmailConfig.javaMailSender() faz takeIf { it.isNotBlank() } antes de aplicá-los ao
    // JavaMailSenderImpl, portanto deixar em branco equivale a não autenticar (ex: Mailpit local).
    val username: String,
    val password: String,
    val auth: Boolean,
    val starttls: Boolean,
)
