package com.demodash.backend.modules.email.domain.port

import com.demodash.backend.modules.email.domain.model.EmailMensagem

/**
 * Port de saída para envio de emails.
 *
 * O envio é assíncrono e fire-and-forget: o chamador não recebe confirmação
 * de entrega nem exceção em caso de falha. Falhas são logadas via
 * [AsyncUncaughtExceptionHandler][com.demodash.backend.config.AsyncConfig].
 *
 * Para cenários que exigem garantia de entrega (at-least-once), usar o padrão
 * outbox (gravar na mesma transação + pump em background) em vez desta interface.
 */
fun interface EmailSender {
    fun send(message: EmailMensagem)
}
