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
 * [DemodashSchemaCreator] cria o schema via JDBC. [LiquibaseDependsOnSchemaCreatorPostProcessor]
 * adiciona programaticamente `@DependsOn("demodashSchemaCreator")` ao bean `liquibase` do
 * Liquibase, garantindo a ordem independentemente do mecanismo de spring.sql.init e evitando
 * a condição de corrida de inicialização observada com Testcontainers.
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
    private val log = LoggerFactory.getLogger(javaClass)

    override fun afterPropertiesSet() {
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.execute("CREATE SCHEMA IF NOT EXISTS demodash")
            }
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
    private val log = LoggerFactory.getLogger(javaClass)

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
