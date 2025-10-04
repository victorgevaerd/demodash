package com.demodash.backend.modules.status.infrastructure.persistence.repository

import com.demodash.backend.modules.status.domain.model.DatabaseStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import kotlin.system.measureNanoTime

@Repository
class StatusRepositoryImpl(
    private val jdbcTemplate: JdbcTemplate,
) : StatusRepository {
    override fun getDatabaseStatus(): DatabaseStatus {
        try {
            lateinit var version: String
            var maxConnections = 0
            var openedConnections = 0

            val latencyNanos =
                measureNanoTime {
                    version = jdbcTemplate.queryForObject("SELECT version();", String::class.java) ?: ""
                }
            val latencyMs = latencyNanos / 1_000_000.0

            jdbcTemplate.queryForObject("SHOW max_connections;", String::class.java)?.let {
                maxConnections = it.toInt()
            }

            jdbcTemplate
                .queryForObject(
                    "SELECT count(*)::int FROM pg_stat_activity WHERE datname = current_database();",
                    Int::class.java,
                )?.let {
                    openedConnections = it
                }

            return DatabaseStatus(
                status = "healthy",
                maxConnections = maxConnections,
                openedConnections = openedConnections,
                latency = latencyMs,
                version = formatVersion(version),
            )
        } catch (_: Exception) {
            return DatabaseStatus("unhealthy", 0, 0, 0.0, "")
        }
    }

    private fun formatVersion(versionString: String): String {
        // Exemplo: "PostgreSQL 14.7 (Debian 14.7-1.pgdg110+1) on x86_64..." -> "14.7"
        return versionString.split(" ")[1]
    }
}
