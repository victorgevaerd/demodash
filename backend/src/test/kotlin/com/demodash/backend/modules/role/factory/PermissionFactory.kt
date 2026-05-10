package com.demodash.backend.modules.role.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import com.demodash.backend.modules.role.infrastructure.persistence.mapper.PermissionPersistenceMapper
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import org.springframework.stereotype.Component
import java.util.UUID
import java.util.function.Consumer

@Component
class PermissionFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val permissionJpaRepository: PermissionJpaRepository,
    private val mapper: PermissionPersistenceMapper,
) : DataFactory<Permission, PermissionFactory.Spec>(
        creationStrategy,
        persister = { perm ->
            mapper.toDomain(permissionJpaRepository.save(PermissionEntity(perm.id, perm.nome, perm.sistema)))
        },
    ) {
    override fun build(spec: Spec): Permission =
        Permission(
            id = spec.id.get(),
            nome = spec.nome.get(),
            sistema = spec.sistema.get(),
        )

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.id.setDefault { UUID.randomUUID() }
        spec.nome.setDefault { "RECURSO_${faker.lorem().characters(6).uppercase()}:ACAO" }
        spec.sistema.setDefault { false }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> = Consumer { it.nome.set("${spec.nome.get()}_$index") }

    class Spec {
        val id = SpecValue<UUID>()
        val nome = SpecValue<String>()
        val sistema = SpecValue<Boolean>()
    }
}
