package com.demodash.backend.modules.status.application.impl

import com.demodash.backend.modules.status.application.port.GetStatusUseCase
import com.demodash.backend.modules.status.domain.model.Status
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.ZonedDateTime

@Service
class GetStatusUseCaseImpl(
    private val clock: Clock
) : GetStatusUseCase {
    override fun execute(): Status {
        return Status(
            status = "OK",
            timestamp = ZonedDateTime.now(clock)
        )
    }
}
