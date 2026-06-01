package com.demodash.backend.modules.reset_senha.application.impl

import com.demodash.backend.config.AppFrontendProperties
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class MontarEmailResetSenhaService(
    private val frontendProperties: AppFrontendProperties,
    @Value("\${app.reset-senha.token-ttl-horas:48}") private val ttlHoras: Long,
) {
    fun montar(
        nomeUsuario: String,
        emailDestino: String,
        tokenClaro: String,
    ): EmailMensagem {
        val baseUrl = frontendProperties.baseUrl.trimEnd('/')
        val link = "$baseUrl/resetar-senha?token=$tokenClaro"
        val corpo =
            """
            Olá, $nomeUsuario!

            O administrador do DeMoDash solicitou o reset da sua senha. Para definir uma nova senha, acesse o link abaixo:

            $link

            Este link expira em $ttlHoras horas.

            Se você não esperava este email, entre em contato com o administrador do sistema.

            Atenciosamente,
            DeMoDash
            """.trimIndent()
        return EmailMensagem(
            para = emailDestino,
            assunto = "Reset de senha DeMoDash",
            corpo = corpo,
        )
    }
}
