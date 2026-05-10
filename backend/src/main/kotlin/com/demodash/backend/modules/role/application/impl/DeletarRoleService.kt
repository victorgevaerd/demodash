package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.port.DeletarRoleUseCase
import com.demodash.backend.modules.role.domain.exception.RoleSistemaImutavelException
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class DeletarRoleService(
    private val roleRepository: RoleRepository,
    private val sessionInvalidacaoService: SessionInvalidacaoService,
) : DeletarRoleUseCase {
    /**
     * Ordem: carrega role → bloqueia sistema → verifica usuários atribuídos → invalida sessões
     * → delete (try/catch DataIntegrityViolationException para tratar race entre check e delete).
     * A invalidação fica antes do delete; em caso de race, o catch cobre o delete falho.
     */
    override fun execute(id: UUID) {
        val role =
            roleRepository.findById(id)
                ?: throw ResourceNotFoundException("Perfil", id.toString())

        if (role.sistema) {
            throw RoleSistemaImutavelException(role.nome)
        }

        if (roleRepository.existsUsuariosWithRole(id)) {
            throw ConflictException(
                message = "O perfil '${role.nome}' está atribuído a um ou mais usuários e não pode ser excluído.",
                userAction = "Remova o perfil de todos os usuários antes de excluí-lo.",
            )
        }

        sessionInvalidacaoService.invalidarSessoesDoUsuariosComRole(id)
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
