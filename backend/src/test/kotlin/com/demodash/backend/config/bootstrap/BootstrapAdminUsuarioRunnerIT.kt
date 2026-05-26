package com.demodash.backend.config.bootstrap

import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.usuario.infrastructure.persistence.repository.UsuarioJpaRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.http.HttpStatus

@DisplayName("BootstrapAdminUsuarioRunner")
class BootstrapAdminUsuarioRunnerIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var runner: BootstrapAdminUsuarioRunner

    @Autowired
    private lateinit var usuarioJpaRepository: UsuarioJpaRepository

    companion object {
        private const val ADMIN_EMAIL = "admin@test.local"
        private const val ADMIN_PASSWORD = "Senha123Teste"
        private const val LOGIN_URL = "/v1/auth/login"
    }

    @BeforeEach
    fun ensureAdminExists() {
        // Após cada teardown o DB é limpo; re-cria o admin antes de cada teste.
        runner.run(DefaultApplicationArguments())
    }

    @Nested
    @DisplayName("Bootstrap inicial")
    inner class BootstrapInicial {
        @Test
        @DisplayName("Admin criado pelo bootstrap consegue fazer login")
        fun `admin criado pelo bootstrap consegue fazer login`() {
            val request = mapOf("email" to ADMIN_EMAIL, "password" to ADMIN_PASSWORD)
            val response = restTemplate.postForEntity(LOGIN_URL, request, Void::class.java)

            assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        }

        @Test
        @DisplayName("Admin criado pelo bootstrap tem deveAlterarSenha=true")
        fun `admin criado pelo bootstrap tem deveAlterarSenha true`() {
            val entity = usuarioJpaRepository.findByEmailIgnoreCase(ADMIN_EMAIL)

            assertThat(entity).isNotNull
            assertThat(entity!!.deveAlterarSenha).isTrue()
            assertThat(entity.superuser).isTrue()
            assertThat(entity.ativo).isTrue()
        }
    }

    @Nested
    @DisplayName("Idempotência")
    inner class Idempotencia {
        @Test
        @DisplayName("Chamar runner duas vezes não duplica o admin")
        fun `chamar runner duas vezes nao duplica o admin`() {
            // Admin já foi criado no @BeforeEach; chama novamente
            runner.run(DefaultApplicationArguments())

            val totalSuperusers = usuarioJpaRepository.findAll().count { it.superuser }
            assertThat(totalSuperusers).isEqualTo(1)
        }
    }
}
