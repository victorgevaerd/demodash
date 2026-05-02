package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.port.CriarRoleUseCase
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.exception.RoleNomeDuplicadoException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.PermissionRepository
import com.demodash.backend.modules.role.domain.port.RoleRepository
import java.time.Clock
import java.time.Instant

class CriarRoleService(
    private val roleRepository: RoleRepository,
    private val permissionRepository: PermissionRepository,
    private val clock: Clock,
) : CriarRoleUseCase {
    override fun execute(
        command: CriarRoleUseCase.CriarRoleCommand,
        superuser: Boolean,
    ): Role {
        if (roleRepository.existsByNomeIgnoreCase(command.nome)) {
            throw RoleNomeDuplicadoException(command.nome)
        }

        val permissions = resolvePermissions(command.permissionIds, superuser)
        val now = Instant.now(clock)

        val role =
            Role.create(
                nome = command.nome,
                descricao = command.descricao,
                permissions = permissions.toSet(),
                createdAt = now,
                updatedAt = now,
            )

        return roleRepository.save(role)
    }

    private fun resolvePermissions(
        permissionIds: Set<java.util.UUID>,
        superuser: Boolean,
    ): List<com.demodash.backend.modules.role.domain.model.Permission> {
        val found = permissionRepository.findAllByIdIn(permissionIds)

        val notFound = permissionIds - found.map { it.id }.toSet()
        if (notFound.isNotEmpty()) {
            throw ResourceNotFoundException("Permissão", notFound.first().toString())
        }

        if (!superuser && found.any { it.sistema }) {
            throw PermissaoSistemaRequerAdminException()
        }

        return found
    }
}
