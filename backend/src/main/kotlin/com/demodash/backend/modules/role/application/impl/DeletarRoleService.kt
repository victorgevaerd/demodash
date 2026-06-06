package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.port.DeletarRoleUseCase
import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.exception.RoleSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.exception.UltimaRolePadraoException
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class DeletarRoleService(
    private val roleRepository: RoleRepository,
    private val sessionInvalidacaoService: SessionInvalidacaoUseCase,
) : DeletarRoleUseCase {
    override fun execute(
        id: UUID,
        callerSuperuser: Boolean,
    ) {
        val role =
            roleRepository.findById(id)
                ?: throw ResourceNotFoundException("Perfil", id.toString())

        if (role.sistema && !callerSuperuser) {
            throw RoleSistemaRequerAdminException()
        }

        // Impede excluir a última role padrão
        if (role.padrao && roleRepository.countPadrao() <= 1) {
            throw UltimaRolePadraoException()
        }

        if (roleRepository.existsUsuariosWithRole(id)) {
            throw ConflictException(
                message = "O perfil '${role.nome}' está atribuído a um ou mais usuários e não pode ser excluído.",
                userAction = "Remova o perfil de todos os usuários antes de excluí-lo.",
            )
        }

        sessionInvalidacaoService.invalidarSessoesDosUsuariosComRole(id)
        try {
            roleRepository.deleteById(id)
        } catch (ex: DataIntegrityViolationException) {
            throw ConflictException(
                message =
                    "O perfil '${role.nome}' foi atribuído a um usuário durante a operação e não pode ser excluído.",
                userAction = "Tente novamente após remover a atribuição.",
            )
        }
    }
}
