package com.demodash.backend.config.bootstrap

import com.demodash.backend.modules.role.domain.model.Permission
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Instant

/**
 * Semente de roles iniciais do sistema.
 *
 * Lógica condicional:
 * - Sistema novo (count == 0) → cria **todas** as roles da lista.
 * - Existe ao menos um role, mas nenhum é padrão (countPadrao == 0) → cria **apenas as roles padrão**
 *   da lista, restaurando a invariante ≥1 role padrão.
 * - Ao menos um role padrão já existe → não faz nada (idempotente).
 *
 * Para personalizar os roles iniciais, edite [rolesIniciais] ou injete a lista
 * via [BootstrapRolesProperties] quando houver necessidade de configuração externa.
 */
@Component
@Order(3) // 1=admin, 2=permissions, 3=roles — ordem explícita; roles dependem das permissions no banco
class BootstrapRolesRunner(
    private val roleRepository: RoleRepository,
    private val clock: Clock,
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(BootstrapRolesRunner::class.java)

    data class RoleSeed(
        val nome: String,
        val descricao: String?,
        val sistema: Boolean,
        val padrao: Boolean,
        val permissions: Set<Permission> = emptySet(),
    )

    private val rolesIniciais: List<RoleSeed> =
        listOf(
            RoleSeed(
                nome = "Membro",
                descricao = "Perfil base atribuído a todos os membros do capítulo.",
                sistema = false,
                padrao = true,
                permissions = emptySet(),
            ),
        )

    override fun run(args: ApplicationArguments) {
        val totalRoles = roleRepository.count()
        val totalPadrao = roleRepository.countPadrao()

        val sementes: List<RoleSeed> =
            when {
                totalRoles == 0L -> {
                    log.info(
                        "BootstrapRolesRunner: sistema sem roles — criando lista completa (${rolesIniciais.size} role(s)).",
                    )
                    rolesIniciais
                }
                totalPadrao == 0L -> {
                    val padroes = rolesIniciais.filter { it.padrao }
                    log.info(
                        "BootstrapRolesRunner: roles existem mas nenhum é padrão — criando ${padroes.size} role(s) padrão.",
                    )
                    padroes
                }
                else -> {
                    log.debug("BootstrapRolesRunner: ao menos um role padrão existe — nada a fazer.")
                    emptyList()
                }
            }

        val now = Instant.now(clock)
        sementes.forEach { seed ->
            if (roleRepository.existsByNomeIgnoreCase(seed.nome)) {
                log.warn("BootstrapRolesRunner: role '${seed.nome}' já existe — semente ignorada.")
                return@forEach
            }
            val role =
                Role.create(
                    nome = seed.nome,
                    descricao = seed.descricao,
                    sistema = seed.sistema,
                    padrao = seed.padrao,
                    permissions = seed.permissions,
                    createdAt = now,
                    updatedAt = now,
                )
            roleRepository.save(role)
            log.info("BootstrapRolesRunner: role '${role.nome}' criado (padrao=${role.padrao}).")
        }
    }
}
