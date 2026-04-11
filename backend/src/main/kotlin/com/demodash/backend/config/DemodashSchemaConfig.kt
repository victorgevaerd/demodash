package com.demodash.backend.config

import org.slf4j.LoggerFactory
import org.springframework.beans.BeansException
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.beans.factory.support.BeanDefinitionRegistry
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

/**
 * Garante que o schema `demodash` exista antes de o Liquibase tentar criar
 * suas próprias tabelas de controle (TB_MIGRACAO, TB_MIGRACAO_TRAVA) nele.
 *
 * [DemodashSchemaCreator] cria o schema via JDBC no ciclo `afterPropertiesSet`.
 * [LiquibaseDependsOnSchemaCreatorPostProcessor] adiciona programaticamente
 * `@DependsOn("demodashSchemaCreator")` ao bean `liquibase`, garantindo a ordem de inicialização
 * independentemente da auto-configuração do Spring — em particular, evitando a condição de corrida
 * observada com o driver Testcontainers 2.0.3 onde `spring.sql.init` não é executado antes do
 * Liquibase.
 *
 * Este é o mecanismo **autoritativo** de criação do schema. O usuário do banco de dados precisa
 * ter o privilégio `CREATE` no database para que este bean inicialize com sucesso.
 */
@Configuration(proxyBeanMethods = false)
class DemodashSchemaConfig {
    @Bean
    fun demodashSchemaCreator(dataSource: DataSource): DemodashSchemaCreator = DemodashSchemaCreator(dataSource)

    @Bean
    fun liquibaseDependsOnSchemaCreator(): LiquibaseDependsOnSchemaCreatorPostProcessor =
        LiquibaseDependsOnSchemaCreatorPostProcessor()
}

class DemodashSchemaCreator(
    private val dataSource: DataSource,
) : InitializingBean {
    companion object {
        private val log = LoggerFactory.getLogger(DemodashSchemaCreator::class.java)
    }

    override fun afterPropertiesSet() {
        try {
            dataSource.connection.use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.execute("CREATE SCHEMA IF NOT EXISTS demodash")
                }
            }
        } catch (e: Exception) {
            throw IllegalStateException(
                "Falha ao criar schema 'demodash'. Verifique se o usuário do banco tem privilégio CREATE no database.",
                e,
            )
        }
        log.info("Schema 'demodash' criado (ou já existia)")
    }
}

/**
 * Adiciona programaticamente `@DependsOn("demodashSchemaCreator")` ao bean do Liquibase
 * (`liquibase`), garantindo que [DemodashSchemaCreator.afterPropertiesSet] execute antes
 * de qualquer inicialização do Liquibase, independentemente da auto-configuração do Spring.
 */
class LiquibaseDependsOnSchemaCreatorPostProcessor : BeanDefinitionRegistryPostProcessor {
    companion object {
        private val log = LoggerFactory.getLogger(LiquibaseDependsOnSchemaCreatorPostProcessor::class.java)
    }

    override fun postProcessBeanDefinitionRegistry(registry: BeanDefinitionRegistry) {
        val result = runCatching { registry.getBeanDefinition("liquibase") }
        result.onSuccess { beanDef ->
            beanDef.setDependsOn(*(beanDef.dependsOn ?: emptyArray()), "demodashSchemaCreator")
        }
        result.onFailure {
            log.warn("Bean 'liquibase' não encontrado — ordering demodashSchemaCreator→liquibase não garantido.")
        }
    }

    @Throws(BeansException::class)
    override fun postProcessBeanFactory(beanFactory: ConfigurableListableBeanFactory) {
        // Sem ação — apenas a modificação de definições de beans é necessária.
    }
}
