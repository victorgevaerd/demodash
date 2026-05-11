package com.demodash.backend.modules.ativacao.application

import com.demodash.backend.config.AppFrontendProperties
import com.demodash.backend.modules.ativacao.application.impl.MontarEmailAtivacaoService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("MontarEmailAtivacaoService")
class MontarEmailAtivacaoServiceTest {
    private val service = MontarEmailAtivacaoService(AppFrontendProperties(baseUrl = "http://localhost:3000"))

    @Test
    @DisplayName("Assunto é 'Ative sua conta DeMoDash'")
    fun `assunto correto`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.assunto).isEqualTo("Ative sua conta DeMoDash")
    }

    @Test
    @DisplayName("Corpo contém link com baseUrl e token")
    fun `corpo contem link correto`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.corpo).contains("http://localhost:3000/ativar?token=tokenXYZ")
    }

    @Test
    @DisplayName("Trailing slash na baseUrl é removido")
    fun `trailing slash removido da url`() {
        val serviceComSlash =
            MontarEmailAtivacaoService(AppFrontendProperties(baseUrl = "http://localhost:3000/"))
        val email = serviceComSlash.montar("Maria", "maria@test.com", "tokenABC")

        assertThat(email.corpo).contains("http://localhost:3000/ativar?token=tokenABC")
        assertThat(email.corpo).doesNotContain("//ativar")
    }

    @Test
    @DisplayName("Destinatário é o emailDestino informado")
    fun `destinatario correto`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.para).isEqualTo("joao@test.com")
    }

    @Test
    @DisplayName("Corpo contém aviso de expiração")
    fun `corpo contem aviso de expiracao`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.corpo).containsIgnoringCase("48 horas")
    }

    @Test
    @DisplayName("URL de produção é usada quando configurada")
    fun `usa url de producao`() {
        val serviceProd = MontarEmailAtivacaoService(AppFrontendProperties(baseUrl = "https://demodash.com.br"))
        val email = serviceProd.montar("Ana", "ana@test.com", "tkProd")

        assertThat(email.corpo).contains("https://demodash.com.br/ativar?token=tkProd")
    }
}
