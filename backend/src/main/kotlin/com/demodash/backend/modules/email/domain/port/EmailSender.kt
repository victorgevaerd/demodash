package com.demodash.backend.modules.email.domain.port

import com.demodash.backend.modules.email.domain.model.EmailMensagem

/**
 * Port de saída para envio de emails.
 *
 * Implementações lançam exceção em caso de falha de entrega. O chamador decide
 * a estratégia de tratamento:
 * - Síncrono: chamar [send] diretamente — falha propaga como erro HTTP.
 * - Fire-and-forget: delegar via [EmailDispatcher][com.demodash.backend.modules.email.application.EmailDispatcher]
 *   — falha é logada em background sem interromper o fluxo principal.
 */
fun interface EmailSender {
    fun send(message: EmailMensagem)
}
