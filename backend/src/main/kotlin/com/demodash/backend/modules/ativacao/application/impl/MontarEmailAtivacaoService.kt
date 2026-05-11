package com.demodash.backend.modules.ativacao.application.impl

import com.demodash.backend.modules.email.domain.model.EmailMensagem
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class MontarEmailAtivacaoService(
    @Value("\${app.frontend.base-url:http://localhost:3000}")
    private val frontendBaseUrl: String,
) {
    fun montar(
        nomeMembro: String,
        emailDestino: String,
        tokenClaro: String,
    ): EmailMensagem {
        val baseUrl = frontendBaseUrl.trimEnd('/')
        val link = "$baseUrl/ativar?token=$tokenClaro"
        val corpo =
            """
            Olá, $nomeMembro!

            Sua conta no DeMoDash foi criada. Para ativá-la e definir sua senha, acesse o link abaixo:

            $link

            Este link expira em 48 horas.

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
