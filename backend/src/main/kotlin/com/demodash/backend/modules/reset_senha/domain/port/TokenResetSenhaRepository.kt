package com.demodash.backend.modules.reset_senha.domain.port

import com.demodash.backend.modules.reset_senha.domain.model.TokenResetSenha
import java.util.UUID

interface TokenResetSenhaRepository {
    fun save(token: TokenResetSenha): TokenResetSenha

    fun update(token: TokenResetSenha): TokenResetSenha

    fun findByTokenHash(tokenHash: String): TokenResetSenha?

    fun invalidarTokensAtivos(usuarioId: UUID)
}
