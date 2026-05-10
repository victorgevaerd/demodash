package com.demodash.backend.config.bootstrap

import com.demodash.backend.modules.role.domain.model.Permissao
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class PermissionsBootstrapRunner(
    private val permissionJpaRepository: PermissionJpaRepository,
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(PermissionsBootstrapRunner::class.java)

    override fun run(args: ApplicationArguments) {
        val existentes = permissionJpaRepository.findAll().associateBy { it.nome }
        var criadas = 0
        var atualizadas = 0
        var sincronizadas = 0

        for (permissao in Permissao.entries) {
            val existente = existentes[permissao.codigo]
            when {
                existente == null -> {
                    permissionJpaRepository.save(
                        PermissionEntity(
                            id = UUID.randomUUID(),
                            nome = permissao.codigo,
                            sistema = permissao.sistema,
                        ),
                    )
                    criadas++
                }
                existente.sistema != permissao.sistema -> {
                    permissionJpaRepository.save(existente.copy(sistema = permissao.sistema))
                    atualizadas++
                }
                else -> sincronizadas++
            }
        }

        log.info(
            "PermissionsBootstrapRunner: $criadas criada(s), $atualizadas atualizada(s), $sincronizadas já em sincronia.",
        )
    }
}
