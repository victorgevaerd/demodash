package com.demodash.backend.config.bootstrap

import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.bootstrap")
data class BootstrapProperties(
    val adminUsername: String = "",
    @field:NotBlank(message = "app.bootstrap.admin-email é obrigatório quando nenhum superuser existe.")
    @field:Email(message = "app.bootstrap.admin-email não é um endereço de e-mail válido.")
    val adminEmail: String = "",
    @field:NotBlank(message = "app.bootstrap.admin-password é obrigatório quando nenhum superuser existe.")
    @field:Size(min = 12, message = "app.bootstrap.admin-password deve ter no mínimo 12 caracteres.")
    @field:Pattern(
        regexp = "^(?=.*[a-zA-Z])(?=.*\\d).+\$",
        message = "app.bootstrap.admin-password deve conter pelo menos uma letra e um dígito.",
    )
    val adminPassword: String = "",
) {
    // Valida os valores APÓS trim para tolerar espaços acidentais em variáveis de ambiente.
    // Chamado apenas quando nenhum superuser existe — validação condicional proposital.
    fun validarCredenciaisObrigatorias(validator: Validator) {
        val trimmed = copy(adminEmail = adminEmail.trim(), adminPassword = adminPassword.trim())
        val violations = validator.validate(trimmed)
        if (violations.isNotEmpty()) {
            throw ConstraintViolationException(violations)
        }
    }
}
