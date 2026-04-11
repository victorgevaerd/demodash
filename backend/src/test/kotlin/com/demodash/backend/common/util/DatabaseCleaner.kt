package com.demodash.backend.common.util

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationListener
import org.springframework.context.annotation.Profile
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import javax.sql.DataSource

@Component
@Profile("integration-test")
class DatabaseCleaner(
    private val jdbcTemplate: JdbcTemplate,
    private val dataSource: DataSource,
) : ApplicationListener<ContextRefreshedEvent> {
    companion object {
        private val log: Logger = LoggerFactory.getLogger(this::class.java)
        private const val SCHEMA_PATTERN = "demodash" // Todas as tabelas do app vivem neste schema
    }

    private var tableNames: List<String> = emptyList()
    private var initialized = false

    /**
     * Este método é chamado quando o contexto do Spring está 100% PRONTO,
     * garantindo que o Liquibase já rodou e criou as tabelas.
     */
    override fun onApplicationEvent(event: ContextRefreshedEvent) {
        // Evita rodar múltiplas vezes
        if (initialized) {
            return
        }

        log.info("DatabaseCleaner: Contexto do Spring pronto. Executando varredura de metadados PÓS-migrações.")

        retrieveDatabaseMetadata()
        initialized = true
    }

    private fun retrieveDatabaseMetadata() {
        try {
            dataSource.connection.use { connection ->
                log.info("... Buscando tabelas (schemaPattern=null, catalog=null)...")

                val tables =
                    connection.metaData.getTables(
                        null,
                        null,
                        "%",
                        arrayOf("TABLE"),
                    )

                val names = mutableListOf<String>()
                log.info("--- [Início da Lista de Tabelas Encontradas pelo Driver] ---")

                while (tables.next()) {
                    val tableSchema = tables.getString("TABLE_SCHEM")?.lowercase()
                    val tableName = tables.getString("TABLE_NAME").lowercase()

                    log.info("... Encontrado: schema=[$tableSchema], tabela=[$tableName]")

                    if (tableSchema == SCHEMA_PATTERN &&
                        tableName != "tb_migracao" &&
                        tableName != "tb_migracao_trava"
                    ) {
                        log.info("    -> [RASTREAMENTO] Adicionando '$tableName' para limpeza.")
                        names.add(tableName)
                    }
                }
                log.info("--- [Fim da Lista de Tabelas Encontradas pelo Driver] ---")

                tableNames = names
                log.info("DatabaseCleaner: Rastreando ${tableNames.size} tabelas para limpeza: $tableNames")

                if (tableNames.isEmpty()) {
                    log.warn(
                        "DatabaseCleaner: Nenhuma tabela de aplicação encontrada para rastreamento. Verifique se o schema '$SCHEMA_PATTERN' está correto.",
                    )
                }
            }
        } catch (e: Exception) {
            log.error("DatabaseCleaner: Falha ao carregar metadados do banco.", e)
            tableNames = emptyList()
        }
    }

    /**
     * Executa a limpeza do banco de dados (específico para Postgres).
     */
    fun resetDatabase() {
        if (tableNames.isEmpty()) {
            return
        }

        val tablesToTruncate =
            tableNames.joinToString(", ") {
                "\"$SCHEMA_PATTERN\".\"$it\""
            }

        val sql = "TRUNCATE TABLE $tablesToTruncate RESTART IDENTITY CASCADE"

        log.debug("DatabaseCleaner: Executando limpeza -> $sql")
        jdbcTemplate.execute(sql)
        log.debug("DatabaseCleaner: Limpeza concluída.")
    }
}
