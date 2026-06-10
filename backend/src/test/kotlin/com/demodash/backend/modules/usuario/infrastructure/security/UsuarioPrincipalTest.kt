package com.demodash.backend.modules.usuario.infrastructure.security

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.UUID

@DisplayName("UsuarioPrincipal — mapeamento de flags para UserDetails")
class UsuarioPrincipalTest {
    private fun principal(
        bloqueado: Boolean,
        pendenteAtivacao: Boolean,
    ) = UsuarioPrincipal(
        usuarioId = UUID.randomUUID(),
        usuarioUsername = "test",
        usuarioEmail = "test@demodash.com",
        membroId = null,
        superuser = false,
        bloqueado = bloqueado,
        pendenteAtivacao = pendenteAtivacao,
        deveAlterarSenha = false,
        passwordHash = "hash",
        grantedAuthorities = emptyList(),
    )

    @Test
    @DisplayName("bloqueado=true, pendente=false → isAccountNonLocked=false, isEnabled=true")
    fun `banido nao bloqueado`() {
        val p = principal(bloqueado = true, pendenteAtivacao = false)
        assertThat(p.isAccountNonLocked).isFalse()
        assertThat(p.isEnabled).isTrue()
    }

    @Test
    @DisplayName("bloqueado=false, pendente=true → isAccountNonLocked=true, isEnabled=false")
    fun `pendente nao banido`() {
        val p = principal(bloqueado = false, pendenteAtivacao = true)
        assertThat(p.isAccountNonLocked).isTrue()
        assertThat(p.isEnabled).isFalse()
    }

    @Test
    @DisplayName("bloqueado=true, pendente=true → ambos falsos (locked prevalece no Spring)")
    fun `banido e pendente`() {
        val p = principal(bloqueado = true, pendenteAtivacao = true)
        assertThat(p.isAccountNonLocked).isFalse()
        assertThat(p.isEnabled).isFalse()
    }

    @Test
    @DisplayName("bloqueado=false, pendente=false → ambos verdadeiros (conta plenamente ativa)")
    fun `ativo sem restricoes`() {
        val p = principal(bloqueado = false, pendenteAtivacao = false)
        assertThat(p.isAccountNonLocked).isTrue()
        assertThat(p.isEnabled).isTrue()
    }
}
