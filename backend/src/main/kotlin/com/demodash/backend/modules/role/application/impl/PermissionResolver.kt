package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.port.PermissionRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
@Transactional(readOnly = true)
class PermissionResolver(
    private val permissionRepository: PermissionRepository,
) {
    fun resolve(
        permissionIds: Set<UUID>,
        superuser: Boolean,
    ): List<Permission> {
        val found = findAndValidateExistence(permissionIds)

        if (!superuser && found.any { it.sistema }) {
            throw PermissaoSistemaRequerAdminException()
        }

        return found
    }

    // Usado na edição: não-superuser pode preservar permissões-sistema já existentes no perfil,
    // mas não pode adicionar nem remover nenhuma delas.
    fun resolveParaEdicao(
        permissionIds: Set<UUID>,
        superuser: Boolean,
        sistemaAtuaisIds: Set<UUID>,
    ): List<Permission> {
        val found = findAndValidateExistence(permissionIds)

        if (!superuser) {
            val sistemaSolicitadas = found.filter { it.sistema }.map { it.id }.toSet()
            if (sistemaSolicitadas != sistemaAtuaisIds) {
                throw PermissaoSistemaRequerAdminException()
            }
        }

        return found
    }

    private fun findAndValidateExistence(permissionIds: Set<UUID>): List<Permission> {
        val found = permissionRepository.findAllByIdIn(permissionIds)
        val notFound = permissionIds - found.map { it.id }.toSet()
        if (notFound.isNotEmpty()) {
            throw ResourceNotFoundException("Permissão", notFound.first().toString())
        }
        return found
    }
}
