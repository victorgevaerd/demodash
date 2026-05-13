package com.demodash.backend.modules.ativacao.application.impl

import com.demodash.backend.config.AppFrontendProperties
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class MontarEmailAtivacaoService(
    private val frontendProperties: AppFrontendProperties,
    @Value("\${app.ativacao.token-ttl-horas:48}") private val ttlHoras: Long,
) {
    fun montar(
        nomeMembro: String,
        emailDestino: String,
        tokenClaro: String,
    ): EmailMensagem {
        val baseUrl = frontendProperties.baseUrl.trimEnd('/')
        val link = "$baseUrl/ativar?token=$tokenClaro"
        // nomeMembro é entrada do admin; interpolação direta é segura porque o corpo é text/plain. Se migrarmos para HTML, sanitizar.
        val corpo =
            """
            Olá, $nomeMembro!

            Sua conta no DeMoDash foi criada. Para ativá-la e definir sua senha, acesse o link abaixo:

            $link

            Este link expira em $ttlHoras horas.

            Se você não esperava este email, ignore-o. Nenhuma ação adicional é necessária.

            Atenciosamente,
            DeMoDash
            """.trimIndent()
        return EmailMensagem(
            para = emailDestino,
            assunto = "Ative sua conta DeMoDash",
            corpo = corpo,
        )
    }
}
