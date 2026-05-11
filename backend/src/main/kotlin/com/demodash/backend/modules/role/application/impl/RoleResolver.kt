package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.domain.exception.RoleSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class RoleResolver(
    private val roleRepository: RoleRepository,
) {
    fun resolve(
        roleIds: Set<UUID>,
        superuser: Boolean,
    ): List<Role> {
        val found = roleRepository.findAllByIdIn(roleIds)

        val notFound = roleIds - found.map { it.id }.toSet()
        if (notFound.isNotEmpty()) {
            throw ResourceNotFoundException("Perfil", notFound.first().toString())
        }

        if (!superuser && found.any { it.sistema }) {
            throw RoleSistemaRequerAdminException()
        }

        return found
    }
}
