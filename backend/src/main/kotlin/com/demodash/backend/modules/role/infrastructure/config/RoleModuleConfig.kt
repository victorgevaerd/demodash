package com.demodash.backend.modules.role.infrastructure.config

import com.demodash.backend.modules.role.application.impl.BuscarRoleService
import com.demodash.backend.modules.role.application.impl.CriarRoleService
import com.demodash.backend.modules.role.application.impl.DeletarRoleService
import com.demodash.backend.modules.role.application.impl.EditarRoleService
import com.demodash.backend.modules.role.application.impl.ListarPermissionsService
import com.demodash.backend.modules.role.application.impl.ListarRolesService
import com.demodash.backend.modules.role.application.impl.PermissionResolver
import com.demodash.backend.modules.role.application.impl.SessionInvalidacaoService
import com.demodash.backend.modules.role.application.port.BuscarRoleUseCase
import com.demodash.backend.modules.role.application.port.CriarRoleUseCase
import com.demodash.backend.modules.role.application.port.DeletarRoleUseCase
import com.demodash.backend.modules.role.application.port.EditarRoleUseCase
import com.demodash.backend.modules.role.application.port.ListarPermissionsUseCase
import com.demodash.backend.modules.role.application.port.ListarRolesUseCase
import com.demodash.backend.modules.role.domain.port.PermissionRepository
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.role.infrastructure.persistence.mapper.PermissionPersistenceMapper
import com.demodash.backend.modules.role.infrastructure.persistence.mapper.RolePersistenceMapper
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionRepositoryImpl
import com.demodash.backend.modules.role.infrastructure.persistence.repository.RoleJpaRepository
import com.demodash.backend.modules.role.infrastructure.persistence.repository.RoleRepositoryImpl
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session
import java.time.Clock

@Configuration
class RoleModuleConfig {
    @Bean
    fun permissionRepository(
        jpaRepository: PermissionJpaRepository,
        mapper: PermissionPersistenceMapper,
    ): PermissionRepository = PermissionRepositoryImpl(jpaRepository, mapper)

    @Bean
    fun roleRepository(
        jpaRepository: RoleJpaRepository,
        permissionJpaRepository: PermissionJpaRepository,
        mapper: RolePersistenceMapper,
        permissionMapper: PermissionPersistenceMapper,
    ): RoleRepository = RoleRepositoryImpl(jpaRepository, permissionJpaRepository, mapper, permissionMapper)

    @Bean
    fun sessionInvalidacaoService(
        sessionRepository: FindByIndexNameSessionRepository<out Session>,
        usuarioRepository: UsuarioRepository,
    ): SessionInvalidacaoService = SessionInvalidacaoService(sessionRepository, usuarioRepository)

    @Bean
    fun permissionResolver(permissionRepository: PermissionRepository): PermissionResolver =
        PermissionResolver(permissionRepository)

    @Bean
    fun listarPermissionsUseCase(permissionRepository: PermissionRepository): ListarPermissionsUseCase =
        ListarPermissionsService(permissionRepository)

    @Bean
    fun criarRoleUseCase(
        roleRepository: RoleRepository,
        permissionResolver: PermissionResolver,
        clock: Clock,
    ): CriarRoleUseCase = CriarRoleService(roleRepository, permissionResolver, clock)

    @Bean
    fun editarRoleUseCase(
        roleRepository: RoleRepository,
        permissionResolver: PermissionResolver,
        sessionInvalidacaoService: SessionInvalidacaoService,
        clock: Clock,
    ): EditarRoleUseCase = EditarRoleService(roleRepository, permissionResolver, sessionInvalidacaoService, clock)

    @Bean
    fun deletarRoleUseCase(
        roleRepository: RoleRepository,
        sessionInvalidacaoService: SessionInvalidacaoService,
    ): DeletarRoleUseCase = DeletarRoleService(roleRepository, sessionInvalidacaoService)

    @Bean
    fun listarRolesUseCase(roleRepository: RoleRepository): ListarRolesUseCase = ListarRolesService(roleRepository)

    @Bean
    fun buscarRoleUseCase(roleRepository: RoleRepository): BuscarRoleUseCase = BuscarRoleService(roleRepository)
}
