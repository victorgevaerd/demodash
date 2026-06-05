package com.demodash.backend.modules.status.application.impl

import com.demodash.backend.config.AppEnvProperties
import com.demodash.backend.modules.status.application.port.GetSystemStatusUseCase
import com.demodash.backend.modules.status.domain.model.DependenciesStatus
import com.demodash.backend.modules.status.domain.model.SystemStatus
import com.demodash.backend.modules.status.domain.model.WebserverStatus
import com.demodash.backend.modules.status.domain.port.EmailStatusChecker
import com.demodash.backend.modules.status.domain.port.SystemStatusRepository
import org.springframework.boot.info.BuildProperties
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.ZonedDateTime

// Sem @Transactional: getDatabaseStatus() usa JdbcTemplate (não JPA) e adquire/devolve
// a conexão por query. Manter a anotação segurava a conexão JDBC durante o probe SMTP,
// causando esgotamento do pool quando o Render disparava health checks em série.
@Service
class GetSystemStatusService(
    private val clock: Clock,
    private val systemStatusRepository: SystemStatusRepository,
    private val emailStatusChecker: EmailStatusChecker,
    env: Environment,
    buildProperties: BuildProperties,
    appEnvProperties: AppEnvProperties,
) : GetSystemStatusUseCase {
    private val provider: String by lazy { appEnvProperties.provider }
    private val environment: String by lazy { env.activeProfiles.ifEmpty { arrayOf("default") }.joinToString(", ") }
    private val timezone: String by lazy { clock.zone.id }
    private val version: String by lazy { buildProperties.version }

    override fun execute(): SystemStatus {
        val dbStatus = systemStatusRepository.getDatabaseStatus()
        val emailStatus = emailStatusChecker.getEmailStatus()

        val webserverStatus =
            WebserverStatus(
                status = "healthy",
                provider = this.provider,
                environment = this.environment,
                timezone = this.timezone,
                version = this.version,
            )

        return SystemStatus(
            updatedAt = ZonedDateTime.now(clock),
            dependencies =
                DependenciesStatus(
                    database = dbStatus,
                    webserver = webserverStatus,
                    email = emailStatus,
                ),
        )
    }
}
