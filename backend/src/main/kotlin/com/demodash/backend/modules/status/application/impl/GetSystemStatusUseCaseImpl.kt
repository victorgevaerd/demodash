package com.demodash.backend.modules.status.application.impl

import com.demodash.backend.modules.status.application.port.GetSystemStatusUseCase
import com.demodash.backend.modules.status.domain.model.DependenciesStatus
import com.demodash.backend.modules.status.domain.model.SystemStatus
import com.demodash.backend.modules.status.domain.model.WebserverStatus
import com.demodash.backend.modules.status.infrastructure.persistence.repository.StatusRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.ZonedDateTime

@Service
class GetSystemStatusUseCaseImpl(
    private val clock: Clock,
    private val statusRepository: StatusRepository,
    // Injeta valores das variáveis de ambiente ou application.yml
    @Value("\${app.env.provider:local}") private val provider: String?,
    @Value("\${app.env.environment:development}") private val environment: String?,
    @Value("\${app.env.timezone:UTC}") private val timezone: String?,
    @Value("\${app.env.version:N/A}") private val version: String?,
) : GetSystemStatusUseCase {
    override fun execute(): SystemStatus {
        val dbStatus = statusRepository.getDatabaseStatus()

        val webserverStatus =
            WebserverStatus(
                status = "healthy",
                provider = provider,
                environment = environment,
                timezone = timezone,
                version = version,
            )

        return SystemStatus(
            updatedAt = ZonedDateTime.now(clock),
            dependencies =
                DependenciesStatus(
                    database = dbStatus,
                    webserver = webserverStatus,
                ),
        )
    }
}
