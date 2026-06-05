package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.port.EditarRoleUseCase
import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.exception.RoleNomeDuplicadoException
import com.demodash.backend.modules.role.domain.exception.RolePadraoComPermissaoSistemaException
import com.demodash.backend.modules.role.domain.exception.RoleSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.exception.UltimaRolePadraoException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class EditarRoleService(
    private val roleRepository: RoleRepository,
    private val permissionResolver: PermissionResolver,
    private val sessionInvalidacaoService: SessionInvalidacaoUseCase,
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

        if (role.sistema && !superuser) {
            throw RoleSistemaRequerAdminException()
        }

        val nomeNormalizado = command.nome.trim().replace(Regex("\\s+"), " ")

        if (roleRepository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, id)) {
            throw RoleNomeDuplicadoException(nomeNormalizado)
        }

        val sistemaAtuaisIds =
            role.permissions
                .filter { it.sistema }
                .map { it.id }
                .toSet()
        val permissions = permissionResolver.resolveParaEdicao(command.permissionIds, superuser, sistemaAtuaisIds)

        // Perfil padrão não pode conter permissões sistema
        if (command.padrao && permissions.any { it.sistema }) {
            throw RolePadraoComPermissaoSistemaException()
        }

        // Impede desmarcar a última role padrão
        if (role.padrao && !command.padrao && roleRepository.countPadrao() <= 1) {
            throw UltimaRolePadraoException()
        }

        val updatedRole =
            role.copy(
                nome = nomeNormalizado,
                descricao = command.descricao,
                padrao = command.padrao,
                permissions = permissions.toSet(),
                updatedAt = Instant.now(clock),
            )

        val saved = roleRepository.update(updatedRole)
        sessionInvalidacaoService.invalidarSessoesDosUsuariosComRole(id)
        return saved
    }
}
