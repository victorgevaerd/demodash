package com.demodash.backend.modules.usuario.factory

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Component
import java.time.Clock
import java.util.function.Consumer

@Component
class UsuarioFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : DataFactory<Usuario, UsuarioFactory.Spec>(creationStrategy, usuarioRepository::save) {
    override fun build(spec: Spec): Usuario {
        val passwordHash = passwordEncoderPort.encode(spec.password.get())
        return Usuario.create(
            username = spec.username.get(),
            email = spec.email.get(),
            passwordHash = passwordHash,
            clock = clock,
            superuser = spec.superuser.get(),
            ativo = spec.ativo.get(),
            deveAlterarSenha = spec.deveAlterarSenha.get(),
        )
    }

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.username.setDefault { faker.name().username().replace("/[_.-]/g".toRegex(), "") }
        spec.email.setDefault { faker.internet().emailAddress("test.$spec.username") }
        spec.password.setDefault { faker.internet().password(8, 72, true, true) }
        spec.superuser.setDefault { false }
        spec.ativo.setDefault { true }
        spec.deveAlterarSenha.setDefault { false }
        return spec
    }

    override fun uniquifySpec(
        spec: Spec,
        index: Int,
    ): Consumer<Spec> =
        Consumer {
            it.username.set("${spec.username.get()}$index")
            it.email.set(
                spec.email.get().let { email ->
                    val parts = email.split("@")
                    "${parts[0]}$index@${parts[1]}"
                },
            )
        }

    class Spec {
        val username = SpecValue<String>()
        val email = SpecValue<String>()
        val password = SpecValue<String>()
        val superuser = SpecValue<Boolean>()
        val ativo = SpecValue<Boolean>()
        val deveAlterarSenha = SpecValue<Boolean>()
    }
}
