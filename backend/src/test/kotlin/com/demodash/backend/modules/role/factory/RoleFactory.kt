package com.demodash.backend.modules.role.factory

import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Instant
import java.util.UUID
import java.util.function.Consumer

@Component
class RoleFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val roleRepository: RoleRepository,
    private val clock: Clock,
) : DataFactory<Role, RoleFactory.Spec>(creationStrategy, roleRepository::save) {
    override fun build(spec: Spec): Role {
        val now = Instant.now(clock)
        return Role(
            id = UUID.randomUUID(),
            nome = spec.nome.get(),
            descricao = spec.descricao.get(),
            sistema = spec.sistema.get(),
            padrao = false,
            permissions = spec.permissions.get(),
            createdAt = now,
            updatedAt = now,
        )
    }

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.nome.setDefault { "Perfil ${faker.lorem().characters(8)}" }
        spec.descricao.setDefault { null }
        spec.sistema.setDefault { false }
        spec.permissions.setDefault { emptySet() }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> = Consumer { it.nome.set("${spec.nome.get()}_$index") }

    class Spec {
        val nome = SpecValue<String>()
        val descricao = SpecValue<String?>()
        val sistema = SpecValue<Boolean>()
        val permissions = SpecValue<Set<Permission>>()
    }
}
