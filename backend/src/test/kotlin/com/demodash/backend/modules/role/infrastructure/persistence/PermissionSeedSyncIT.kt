package com.demodash.backend.modules.role.infrastructure.persistence

import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.config.bootstrap.PermissionsBootstrapRunner
import com.demodash.backend.modules.role.domain.model.Permissao
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments

@DisplayName("PermissionsBootstrapRunner — sincronia DB ↔ enum Permissao")
class PermissionSeedSyncIT : BaseIntegrationTest() {
    @Autowired private lateinit var bootstrapRunner: PermissionsBootstrapRunner

    @Autowired private lateinit var permissionJpaRepository: PermissionJpaRepository

    // BaseIntegrationTest.universalSetUp() trunca o DB antes deste método.
    @BeforeEach
    fun setup() {
        bootstrapRunner.run(DefaultApplicationArguments())
    }

    @Test
    @DisplayName("bootstrap runner deve popular DB com todas as permissões do enum Permissao")
    fun `bootstrap runner deve popular DB com todas as permissoes do enum`() {
        val esperadas = Permissao.entries.map { it.codigo }.toSet()
        val atuais = permissionJpaRepository.findAll().map { it.nome }.toSet()
        assertThat(atuais).isEqualTo(esperadas)
    }

    @Test
    @DisplayName("flag sistema das permissões no DB deve bater com o enum")
    fun `flag sistema das permissoes no DB deve bater com o enum`() {
        val atuais = permissionJpaRepository.findAll().associate { it.nome to it.sistema }
        Permissao.entries.forEach { p ->
            assertThat(atuais[p.codigo])
                .withFailMessage("flag sistema de %s deveria ser %s", p.codigo, p.sistema)
                .isEqualTo(p.sistema)
        }
    }
}
