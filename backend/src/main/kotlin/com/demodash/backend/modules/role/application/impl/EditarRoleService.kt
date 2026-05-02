package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.impl.SessionInvalidacaoService
import com.demodash.backend.modules.role.application.port.EditarRoleUseCase
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.exception.RoleNomeDuplicadoException
import com.demodash.backend.modules.role.domain.exception.RoleSistemaImutavelException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.PermissionRepository
import com.demodash.backend.modules.role.domain.port.RoleRepository
import java.time.Clock
import java.time.Instant
import java.util.UUID

class EditarRoleService(
    private val roleRepository: RoleRepository,
    private val permissionRepository: PermissionRepository,
    private val sessionInvalidacaoService: SessionInvalidacaoService,
    private val clock: Clock,
) : EditarRoleUseCase {
    override fun execute(
        id: UUID,
        command: EditarRoleUseCase.EditarRoleCommand,
        superuser: Boolean,
    ): Role {
        val role =
            roleRepository.findById(id)
                ?: throw ResourceNotFoundException("Perfil", id.toString())

        if (role.sistema) {
            throw RoleSistemaImutavelException(role.nome)
        }

        if (roleRepository.existsByNomeIgnoreCaseAndIdNot(command.nome, id)) {
            throw RoleNomeDuplicadoException(command.nome)
        }

        val permissions = resolvePermissions(command.permissionIds, superuser)

        val updatedRole =
            role.copy(
                nome = command.nome,
                descricao = command.descricao,
                permissions = permissions.toSet(),
                updatedAt = Instant.now(clock),
            )

        val saved = roleRepository.update(updatedRole)
        sessionInvalidacaoService.invalidarSessoesDoUsuariosComRole(id)
        return saved
    }

    private fun resolvePermissions(
        permissionIds: Set<UUID>,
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
