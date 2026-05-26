package com.demodash.backend.common.security

import java.util.UUID

interface AuthorizablePrincipal {
    val principalId: UUID
    val isSuperuser: Boolean
    val authorityNames: Set<String>
}
