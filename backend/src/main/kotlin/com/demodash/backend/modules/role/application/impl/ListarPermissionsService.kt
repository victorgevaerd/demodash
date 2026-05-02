package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.modules.role.application.port.ListarPermissionsUseCase
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.port.PermissionRepository

class ListarPermissionsService(
    private val permissionRepository: PermissionRepository,
) : ListarPermissionsUseCase {
    override fun execute(superuser: Boolean): List<Permission> =
        if (superuser) {
            permissionRepository.findAll()
        } else {
            permissionRepository.findAllBySistema(false)
        }
}
