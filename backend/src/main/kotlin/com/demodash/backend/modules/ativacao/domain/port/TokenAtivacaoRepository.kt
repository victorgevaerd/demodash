package com.demodash.backend.modules.ativacao.domain.port

import com.demodash.backend.modules.ativacao.domain.model.TokenAtivacao
import java.util.UUID

interface TokenAtivacaoRepository {
    fun save(token: TokenAtivacao): TokenAtivacao

    fun update(token: TokenAtivacao): TokenAtivacao

    fun findByTokenHash(tokenHash: String): TokenAtivacao?

    fun invalidarTokensAtivos(usuarioId: UUID)
}
