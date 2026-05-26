package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.config.BaseIntegrationTest
import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.time.LocalDate

@DisplayName("GET /v1/me — campos sensíveis via allowOwner")
class MeAllowOwnerIT : BaseIntegrationTest() {
    companion object {
        private val CAMPOS_SENSIVEIS = listOf("id_de_molay", "data_nascimento", "data_iniciacao", "data_elevacao")
    }

    @Test
    @DisplayName("dono sem USUARIO:LER_COMPLETO vê os 4 campos sensíveis de /v1/me via allowOwner")
    fun `dono sem ler completo ve campos sensiveis no me`() {
        val email = "membro.me@test.com"
        val password = "membroSenha123"

        val membro =
            membroFactory.create {
                it.email.set(email)
                it.nome.set("Membro Me Teste")
                it.idDeMolay.set("DM-ME-001")
                it.dataNascimento.set(LocalDate.of(2000, 1, 15))
                it.dataIniciacao.set(LocalDate.of(2018, 6, 1))
            }
        usuarioFactory.create {
            it.email.set(email)
            it.password.set(password)
            it.membroId.set(membro.id)
        }

        val headers = loginAs(email, password)
        val response =
            restTemplate.exchange(
                "/v1/me",
                HttpMethod.GET,
                HttpEntity<Void>(headers),
                JsonNode::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body!!
        CAMPOS_SENSIVEIS.forEach { campo ->
            assertThat(body.has(campo))
                .withFailMessage("Campo sensível '$campo' deveria estar presente em /v1/me para o dono")
                .isTrue()
        }
        assertThat(body.get("nome").asText()).isEqualTo("Membro Me Teste")
        assertThat(body.get("id_de_molay").asText()).isEqualTo("DM-ME-001")
        assertThat(body.get("data_nascimento").asText()).isEqualTo("2000-01-15")
        assertThat(body.get("data_iniciacao").asText()).isEqualTo("2018-06-01")
    }

    @Test
    @DisplayName("GET /v1/usuarios/{username} — dono sem LER_COMPLETO vê campos sensíveis via allowOwner")
    fun `dono sem ler completo ve campos sensiveis via get usuario`() {
        val email = "membro.getme@test.com"
        val password = "membroSenha123"

        val membro =
            membroFactory.create {
                it.email.set(email)
                it.idDeMolay.set("DM-GET-002")
                it.dataNascimento.set(LocalDate.of(1999, 5, 20))
                it.dataIniciacao.set(LocalDate.of(2017, 3, 10))
            }
        val usuario =
            usuarioFactory.create {
                it.email.set(email)
                it.password.set(password)
                it.membroId.set(membro.id)
            }

        val permListar = permissionFactory.create { it.nome.set(Permissao.USUARIO_LISTAR.codigo) }
        val roleListar = roleFactory.create { it.permissions.set(setOf(permListar)) }
        usuarioFactory.grantRole(usuario.id, roleListar.id)

        val headers = loginAs(email, password)
        val response =
            restTemplate.exchange(
                "/v1/usuarios/${usuario.username}",
                HttpMethod.GET,
                HttpEntity<Void>(headers),
                JsonNode::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body!!
        CAMPOS_SENSIVEIS.forEach { campo ->
            assertThat(body.has(campo))
                .withFailMessage("Campo '$campo' deveria estar presente para o dono do recurso em GET /v1/usuarios")
                .isTrue()
        }
        assertThat(body.get("id_de_molay").asText()).isEqualTo("DM-GET-002")
    }
}
