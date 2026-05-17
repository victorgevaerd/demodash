package com.demodash.backend.common.security.serialization

import java.util.UUID

interface OwnedResource {
    val ownerId: UUID?
}
