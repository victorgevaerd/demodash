package com.demodash.backend.modules.usuario.infrastructure.persistence

import com.demodash.backend.config.BaseIntegrationTest
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import java.util.UUID

@DisplayName("CHECK ck_usuario_membro_or_superuser")
class CheckConstraintMembroOuSuperuserIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    @DisplayName("Deve rejeitar usuário não-superuser sem membro_id")
    fun `deve rejeitar usuario nao-superuser sem membro_id`() {
        val id = UUID.randomUUID()
        assertThatThrownBy {
            jdbcTemplate.update(
                """
                INSERT INTO demodash.TB_USUARIOS
                  (ID, USERNAME, EMAIL, PASSWORD_HASH, SUPERUSER, ST_ATIVO, ST_BLOQUEADO,
                   ST_PENDENTE_ATIVACAO, ST_DEVE_ALTERAR_SENHA, MEMBRO_ID, CREATED_AT, UPDATED_AT)
                VALUES (?, ?, ?, ?, FALSE, TRUE, FALSE, FALSE, FALSE, NULL, now(), now())
                """.trimIndent(),
                id,
                "check-test-user",
                "check-test@demodash.com",
                "hash-dummy",
            )
        }.isInstanceOf(DataIntegrityViolationException::class.java)
    }

    @Test
    @DisplayName("Deve permitir superuser sem membro_id")
    fun `deve permitir superuser sem membro_id`() {
        val id = UUID.randomUUID()
        jdbcTemplate.update(
            """
            INSERT INTO demodash.TB_USUARIOS
              (ID, USERNAME, EMAIL, PASSWORD_HASH, SUPERUSER, ST_ATIVO, ST_BLOQUEADO,
               ST_PENDENTE_ATIVACAO, ST_DEVE_ALTERAR_SENHA, MEMBRO_ID, CREATED_AT, UPDATED_AT)
            VALUES (?, ?, ?, ?, TRUE, TRUE, FALSE, FALSE, FALSE, NULL, now(), now())
            """.trimIndent(),
            id,
            "superuser-test",
            "superuser-test@demodash.com",
            "hash-dummy",
        )
    }
}
