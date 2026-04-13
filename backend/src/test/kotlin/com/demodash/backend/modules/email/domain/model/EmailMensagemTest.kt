package com.demodash.backend.modules.email.domain.model

import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class EmailMensagemTest {
    @Test
    fun `deve criar mensagem válida`() {
        val mensagem =
            EmailMensagem(
                para = "destino@exemplo.com",
                assunto = "Assunto",
                corpo = "Corpo",
            )
        assert(mensagem.para == "destino@exemplo.com")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   "])
    fun `deve lançar exceção quando para for vazio ou em branco`(para: String) {
        assertThatThrownBy {
            EmailMensagem(para = para, assunto = "Assunto", corpo = "Corpo")
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("'para'")
    }

    @Test
    fun `deve lançar exceção quando para não contiver arroba`() {
        assertThatThrownBy {
            EmailMensagem(para = "invalido-sem-arroba", assunto = "Assunto", corpo = "Corpo")
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("'para'")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   "])
    fun `deve lançar exceção quando assunto for vazio ou em branco`(assunto: String) {
        assertThatThrownBy {
            EmailMensagem(para = "dest@ex.com", assunto = assunto, corpo = "Corpo")
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("'assunto'")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   "])
    fun `deve lançar exceção quando corpo for vazio ou em branco`(corpo: String) {
        assertThatThrownBy {
            EmailMensagem(para = "dest@ex.com", assunto = "Assunto", corpo = corpo)
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("'corpo'")
    }
}
