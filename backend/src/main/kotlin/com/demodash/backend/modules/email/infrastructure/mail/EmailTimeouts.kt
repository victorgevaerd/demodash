package com.demodash.backend.modules.email.infrastructure.mail

internal object EmailTimeouts {
    // JavaMail default = bloqueio infinito; 10 s de conexão e 15 s de leitura/escrita
    // são compatíveis com a recomendação do Resend (<30 s) e evitam esgotar o pool
    // mail-executor em casos de rede lenta ou serviço indisponível.
    const val CONNECTION_MS = 10_000
    const val READ_MS = 15_000
    const val WRITE_MS = 15_000
}
