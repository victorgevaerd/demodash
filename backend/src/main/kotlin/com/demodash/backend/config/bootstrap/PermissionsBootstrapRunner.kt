package com.demodash.backend.config.bootstrap

import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.modules.role.infrastructure.persistence.entity.PermissionEntity
import com.demodash.backend.modules.role.infrastructure.persistence.repository.PermissionJpaRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * Sincroniza o enum [Permissao] com TB_PERMISSIONS no startup. Insere entradas novas e atualiza
 * o flag `sistema`; nunca deleta — rows órfãs ficam no banco até remoção manual.
 *
 * Procedimento para remover uma permissão:
 * 1. Remover a entrada do enum [Permissao] e regenerar `permissions.generated.ts`
 *    (`./mvnw exec:java@gen-permissions-ts`).
 * 2. Criar changelog Liquibase em `db/changelog/vX.Y.Z/role/` que:
 *    a. Remove a permissão de todos os roles:
 *       `DELETE FROM RL_ROLE_PERMISSIONS WHERE PERMISSION_ID IN
 *        (SELECT ID FROM TB_PERMISSIONS WHERE NOME = 'RECURSO:ACAO')`.
 *    b. Remove a row de TB_PERMISSIONS:
 *       `DELETE FROM TB_PERMISSIONS WHERE NOME = 'RECURSO:ACAO'`.
 * 3. Se a permissão estava ativa em sessões abertas, considerar invalidação via
 *    `SessionInvalidacaoService` e comunicar os administradores afetados.
 */
@Component
@Order(2) // 1=admin, 2=permissions, 3=roles — ordem explícita para garantir dependências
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

                else -> {
                    sincronizadas++
                }
            }
        }

        log.info(
            "PermissionsBootstrapRunner: $criadas criada(s), $atualizadas atualizada(s), $sincronizadas já em sincronia.",
        )
    }
}
