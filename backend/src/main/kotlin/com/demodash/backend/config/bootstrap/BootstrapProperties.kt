package com.demodash.backend.config.bootstrap

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.bootstrap")
data class BootstrapProperties(
    val adminUsername: String = "",
    val adminEmail: String = "",
    val adminPassword: String = "",
) {
    fun validarCredenciaisObrigatorias() {
        require(adminEmail.isNotBlank()) {
            "app.bootstrap.admin-email não está configurado e nenhum superuser existe. " +
                "A aplicação não pode iniciar sem um usuário administrador."
        }
        require(adminPassword.isNotBlank()) {
            "app.bootstrap.admin-password não está configurado e nenhum superuser existe. " +
                "A aplicação não pode iniciar sem um usuário administrador."
        }
    }
}
