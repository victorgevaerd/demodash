package com.demodash.backend.common.security.serialization

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.UUID

interface OwnedResource {
    /**
     * Identificador do dono do recurso — usado pelo [SensitiveFieldAccessChecker] para checar
     * se o caller é o dono (allowOwner). Nunca deve aparecer no JSON de resposta.
     */
    @get:JsonIgnore
    val ownerId: UUID?
}
