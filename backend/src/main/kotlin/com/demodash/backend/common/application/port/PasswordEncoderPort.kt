package com.demodash.backend.common.application.port

interface PasswordEncoderPort {
    fun encode(raw: String): String

    fun matches(
        raw: String,
        encoded: String,
    ): Boolean
}
