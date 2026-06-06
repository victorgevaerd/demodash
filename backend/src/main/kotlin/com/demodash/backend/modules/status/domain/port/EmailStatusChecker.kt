package com.demodash.backend.modules.status.domain.port

import com.demodash.backend.modules.status.domain.model.EmailStatus

fun interface EmailStatusChecker {
    fun getEmailStatus(): EmailStatus
}
