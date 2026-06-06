package com.demodash.backend.config.bootstrap

import com.demodash.backend.modules.usuario.application.port.CriarUsuarioAdminUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import jakarta.validation.Validator
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component

@Component
@Order(1) // 1=admin, 2=permissions, 3=roles — ordem explícita para garantir dependências
class BootstrapAdminUsuarioRunner(
    private val criarUsuarioAdminUseCase: CriarUsuarioAdminUseCase,
    private val usuarioRepository: UsuarioRepository,
    private val bootstrapProperties: BootstrapProperties,
    private val validator: Validator,
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(BootstrapAdminUsuarioRunner::class.java)

    override fun run(args: ApplicationArguments) {
        if (usuarioRepository.existsBySuperuserTrue()) {
            log.info("Usuário admin já existe — bootstrap ignorado.")
            return
        }

        bootstrapProperties.validarCredenciaisObrigatorias(validator)

        val username = bootstrapProperties.adminUsername.trim().ifBlank { "admin" }
        val email = bootstrapProperties.adminEmail.trim()
        val password = bootstrapProperties.adminPassword.trim()

        criarUsuarioAdminUseCase.execute(
            CriarUsuarioAdminUseCase.CriarAdminCommand(
                username = username,
                email = email,
                password = password,
            ),
        )
        log.info("Admin user bootstrapped: $username <$email>")
    }
}
