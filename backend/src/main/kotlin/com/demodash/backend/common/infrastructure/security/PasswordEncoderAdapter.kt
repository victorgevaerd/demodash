package com.demodash.backend.common.infrastructure.security

import com.demodash.backend.common.application.port.PasswordEncoderPort
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class PasswordEncoderAdapter(
    private val springPasswordEncoder: PasswordEncoder,
) : PasswordEncoderPort {
    override fun encode(raw: String): String = springPasswordEncoder.encode(raw)

    override fun matches(
        raw: String,
        encoded: String,
    ): Boolean = springPasswordEncoder.matches(raw, encoded)
}
