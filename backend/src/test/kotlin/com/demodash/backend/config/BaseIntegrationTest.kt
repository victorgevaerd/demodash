package com.demodash.backend.config

import com.demodash.backend.annotation.IntegrationTest
import com.demodash.backend.common.util.DatabaseCleaner
import org.junit.jupiter.api.AfterEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource

@IntegrationTest
abstract class BaseIntegrationTest {
    @Autowired
    protected lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var databaseCleaner: DatabaseCleaner

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun registerTestProperties(registry: DynamicPropertyRegistry) {
            registry.add("app.env.provider") { "provider-test" }
        }
    }

    @AfterEach
    fun universalTearDown() {
        databaseCleaner.resetDatabase()
    }
}
