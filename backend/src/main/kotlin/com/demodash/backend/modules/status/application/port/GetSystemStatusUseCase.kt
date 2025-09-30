package com.demodash.backend.modules.status.application.port

import com.demodash.backend.modules.status.domain.model.SystemStatus

fun interface GetSystemStatusUseCase {
    fun execute(): SystemStatus
}
