package com.demodash.backend.modules.reset_senha.application

import com.demodash.backend.config.AppFrontendProperties
import com.demodash.backend.modules.reset_senha.application.impl.MontarEmailResetSenhaService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("MontarEmailResetSenhaService")
class MontarEmailResetSenhaServiceTest {
    private val service =
        MontarEmailResetSenhaService(
            frontendProperties = AppFrontendProperties(baseUrl = "http://localhost:3000"),
            ttlHoras = 48L,
        )

    @Test
    @DisplayName("Assunto é 'Reset de senha DeMoDash'")
    fun `assunto correto`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.assunto).isEqualTo("Reset de senha DeMoDash")
    }

    @Test
    @DisplayName("Corpo contém link com baseUrl e token")
    fun `corpo contem link correto`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.corpo).contains("http://localhost:3000/resetar-senha?token=tokenXYZ")
    }

    @Test
    @DisplayName("Trailing slash na baseUrl é removido")
    fun `trailing slash removido da url`() {
        val serviceComSlash =
            MontarEmailResetSenhaService(
                frontendProperties = AppFrontendProperties(baseUrl = "http://localhost:3000/"),
                ttlHoras = 48L,
            )
        val email = serviceComSlash.montar("Maria", "maria@test.com", "tokenABC")

        assertThat(email.corpo).contains("http://localhost:3000/resetar-senha?token=tokenABC")
        assertThat(email.corpo).doesNotContain("//resetar-senha")
    }

    @Test
    @DisplayName("Destinatário é o emailDestino informado")
    fun `destinatario correto`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.para).isEqualTo("joao@test.com")
    }

    @Test
    @DisplayName("Corpo contém aviso de expiração com o TTL configurado")
    fun `corpo contem aviso de expiracao`() {
        val email = service.montar("João", "joao@test.com", "tokenXYZ")

        assertThat(email.corpo).containsIgnoringCase("48 horas")
    }

    @Test
    @DisplayName("TTL configurado é refletido no corpo do email")
    fun `ttl configurado e refletido no corpo`() {
        val service72h =
            MontarEmailResetSenhaService(
                frontendProperties = AppFrontendProperties(baseUrl = "http://localhost:3000"),
                ttlHoras = 72L,
            )
        val email = service72h.montar("Pedro", "pedro@test.com", "tokenXYZ")

        assertThat(email.corpo).containsIgnoringCase("72 horas")
        assertThat(email.corpo).doesNotContain("48 horas")
    }

    @Test
    @DisplayName("URL de produção é usada quando configurada")
    fun `usa url de producao`() {
        val serviceProd =
            MontarEmailResetSenhaService(
                frontendProperties = AppFrontendProperties(baseUrl = "https://demodash.com.br"),
                ttlHoras = 48L,
            )
        val email = serviceProd.montar("Ana", "ana@test.com", "tkProd")

        assertThat(email.corpo).contains("https://demodash.com.br/resetar-senha?token=tkProd")
    }
}
