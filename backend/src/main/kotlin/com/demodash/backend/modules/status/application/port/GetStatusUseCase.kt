package com.demodash.backend.modules.status.application.port

import com.demodash.backend.modules.status.domain.model.Status

interface GetStatusUseCase {
    fun execute(): Status
}
