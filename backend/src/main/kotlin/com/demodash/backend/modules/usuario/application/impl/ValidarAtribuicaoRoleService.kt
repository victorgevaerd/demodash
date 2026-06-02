package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
@Transactional(readOnly = true)
class ValidarAtribuicaoRoleService(
    private val roleRepository: RoleRepository,
) : ValidarAtribuicaoRoleUseCase {
    override fun validar(
        roleIds: Set<UUID>,
        superuser: Boolean,
    ): List<Role> {
        if (roleIds.isEmpty()) return emptyList()
        val encontradas = roleRepository.findAllByIdIn(roleIds)
        val naoEncontradas = roleIds - encontradas.map { it.id }.toSet()
        if (naoEncontradas.isNotEmpty()) {
            throw ResourceNotFoundException("Perfil", naoEncontradas.first().toString())
        }
        if (!superuser && encontradas.any { role -> role.permissions.any { it.sistema } }) {
            throw PermissaoSistemaRequerAdminException()
        }
        return encontradas
    }
}
