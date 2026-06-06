package com.demodash.backend.modules.usuario.factory

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.factory.DataFactory
import com.demodash.backend.common.factory.DataFactoryCreationStrategy
import com.demodash.backend.common.factory.DataFactoryInMemoryCreationStrategy
import com.demodash.backend.common.factory.SpecValue
import com.demodash.backend.modules.membro.factory.MembroFactory
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.time.Clock
import java.util.UUID
import java.util.function.Consumer

@Component
class UsuarioFactory(
    creationStrategy: DataFactoryCreationStrategy = DataFactoryInMemoryCreationStrategy(),
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : DataFactory<Usuario, UsuarioFactory.Spec>(creationStrategy, usuarioRepository::save) {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var membroFactory: MembroFactory

    /**
     * Atribui um role a um usuário inserindo direto em RL_USUARIO_ROLES.
     * Helper de relacionamento — não é builder. Usar apenas em ITs (precisa de DB).
     * Para unit tests com Mockito, simule via whenever(repo.findEmailsByRoleId(id)).thenReturn(...).
     */
    fun grantRole(
        usuarioId: UUID,
        roleId: UUID,
    ) {
        jdbcTemplate.update(
            "INSERT INTO demodash.RL_USUARIO_ROLES (ID, USUARIO_ID, ROLE_ID, DATA_INICIO) VALUES (?, ?, ?, timezone('utc', now()))",
            UUID.randomUUID(),
            usuarioId,
            roleId,
        )
    }

    fun revokeRole(
        usuarioId: UUID,
        roleId: UUID,
    ) {
        jdbcTemplate.update(
            "UPDATE demodash.RL_USUARIO_ROLES SET DATA_FIM = timezone('utc', now()) WHERE USUARIO_ID = ? AND ROLE_ID = ? AND DATA_FIM IS NULL",
            usuarioId,
            roleId,
        )
    }

    override fun build(spec: Spec): Usuario {
        val passwordHash = passwordEncoderPort.encode(spec.password.get())
        val resolvedMembroId =
            spec.membroId.get()
                ?: if (!spec.superuser.get()) membroFactory.create().id else null
        return Usuario.create(
            username = spec.username.get(),
            email = spec.email.get(),
            passwordHash = passwordHash,
            clock = clock,
            superuser = spec.superuser.get(),
            bloqueado = spec.bloqueado.get(),
            pendenteAtivacao = spec.pendenteAtivacao.get(),
            deveAlterarSenha = spec.deveAlterarSenha.get(),
            membroId = resolvedMembroId,
            roleIds = spec.roleIds.get(),
        )
    }

    override fun defaultSpec(): Spec {
        val spec = Spec()
        spec.username.setDefault { "usr${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        spec.email.setDefault { faker.internet().emailAddress("test.$spec.username") }
        spec.password.setDefault { faker.internet().password(8, 72, true, true) }
        spec.superuser.setDefault { false }
        spec.bloqueado.setDefault { false }
        spec.pendenteAtivacao.setDefault { false }
        spec.deveAlterarSenha.setDefault { false }
        spec.membroId.setDefault { null }
        spec.roleIds.setDefault { emptySet() }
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
        val bloqueado = SpecValue<Boolean>()
        val pendenteAtivacao = SpecValue<Boolean>()
        val deveAlterarSenha = SpecValue<Boolean>()
        val membroId = SpecValue<UUID?>()
        val roleIds = SpecValue<Set<UUID>>()
    }
}
