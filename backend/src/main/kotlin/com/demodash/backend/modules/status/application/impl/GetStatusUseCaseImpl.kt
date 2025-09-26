package com.demodash.backend.modules.status.application.impl

import com.demodash.backend.modules.status.application.port.GetStatusUseCase
import com.demodash.backend.modules.status.domain.model.Status
import com.demodash.backend.modules.status.infrastructure.persistence.repository.StatusRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.ZonedDateTime

@Service
class GetStatusUseCaseImpl(
    private val clock: Clock,
    private val statusRepository: StatusRepository,
) : GetStatusUseCase {
    override fun execute(): Status =
        Status(
            status = "OK",
            timestamp = ZonedDateTime.now(clock),
            dbStatus = statusRepository.getDbStatus(),
        )
}
