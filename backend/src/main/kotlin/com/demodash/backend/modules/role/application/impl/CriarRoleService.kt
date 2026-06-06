package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.modules.role.application.port.CriarRoleUseCase
import com.demodash.backend.modules.role.domain.exception.RoleNomeDuplicadoException
import com.demodash.backend.modules.role.domain.exception.RolePadraoComPermissaoSistemaException
import com.demodash.backend.modules.role.domain.exception.RoleSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

@Service
@Transactional
class CriarRoleService(
    private val roleRepository: RoleRepository,
    private val permissionResolver: PermissionResolver,
    private val clock: Clock,
) : CriarRoleUseCase {
    override fun execute(
        command: CriarRoleUseCase.CriarRoleCommand,
        superuser: Boolean,
    ): Role {
        if (command.sistema && !superuser) {
            throw RoleSistemaRequerAdminException()
        }

        val nomeNormalizado = command.nome.trim().replace(Regex("\\s+"), " ")

        if (roleRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw RoleNomeDuplicadoException(nomeNormalizado)
        }

        val permissions = permissionResolver.resolve(command.permissionIds, superuser)

        // Perfil padrão não pode conter permissões sistema
        if (command.padrao && permissions.any { it.sistema }) {
            throw RolePadraoComPermissaoSistemaException()
        }

        val now = Instant.now(clock)

        val role =
            Role.create(
                nome = nomeNormalizado,
                descricao = command.descricao,
                sistema = command.sistema,
                padrao = command.padrao,
                permissions = permissions.toSet(),
                createdAt = now,
                updatedAt = now,
            )

        return roleRepository.save(role)
    }
}
