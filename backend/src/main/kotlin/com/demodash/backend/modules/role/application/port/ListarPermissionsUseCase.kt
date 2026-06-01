package com.demodash.backend.modules.role.application.port

import com.demodash.backend.modules.role.domain.model.Permission

interface ListarPermissionsUseCase {
    fun execute(superuser: Boolean): List<Permission>
}
