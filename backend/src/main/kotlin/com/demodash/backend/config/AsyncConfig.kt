package com.demodash.backend.config

import org.slf4j.LoggerFactory
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.SyncTaskExecutor
import org.springframework.scheduling.annotation.AsyncConfigurer
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.Executor

@Configuration
@EnableAsync
class AsyncConfig : AsyncConfigurer {
    companion object {
        private val log = LoggerFactory.getLogger(AsyncConfig::class.java)
    }

    /**
     * Executor genérico usado como default para todos os métodos @Async sem qualifier explícito.
     * Impede que o Spring recorra ao SimpleAsyncTaskExecutor (unbounded, sem rejeição).
     */
    @Bean(name = ["asyncExecutor"])
    fun asyncExecutor(): Executor {
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 2
        executor.maxPoolSize = 10
        executor.queueCapacity = 100
        executor.setThreadNamePrefix("async-")
        executor.initialize()
        return executor
    }

    /**
     * Executor dedicado para envio de emails (@Async("mailExecutor")).
     * Pool menor e separado para evitar que picos de envio de email bloqueiem outras tasks.
     *
     * Quando [syncMode] é `true` (ex.: perfil integration-test), usa [SyncTaskExecutor] para
     * entregar e-mails de forma síncrona no thread do chamador — elimina race conditions em ITs
     * onde o e-mail assíncrono pode chegar após o teardown limpar o Mailpit.
     */
    @Bean(name = ["mailExecutor"])
    fun mailExecutor(
        @Value("\${app.mail.executor.sync:false}") syncMode: Boolean,
    ): Executor {
        if (syncMode) return SyncTaskExecutor()
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 2
        executor.maxPoolSize = 5
        executor.queueCapacity = 50
        executor.setThreadNamePrefix("mail-")
        executor.initialize()
        return executor
    }

    override fun getAsyncExecutor(): Executor = asyncExecutor()

    override fun getAsyncUncaughtExceptionHandler(): AsyncUncaughtExceptionHandler =
        AsyncUncaughtExceptionHandler { ex, method, _ ->
            // Fire-and-forget: não relançamos a exceção, apenas registramos para observabilidade.
            log.error(
                "Falha não tratada em método @Async: ${method.declaringClass.simpleName}.${method.name}",
                ex,
            )
        }
}
