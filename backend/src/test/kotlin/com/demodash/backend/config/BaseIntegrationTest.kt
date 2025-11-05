package com.demodash.backend.config

import com.demodash.backend.annotation.IntegrationTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource

@IntegrationTest
abstract class BaseIntegrationTest {
    @Autowired
    protected lateinit var restTemplate: TestRestTemplate

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun registerTestProperties(registry: DynamicPropertyRegistry) {
            registry.add("app.env.provider") { "provider-test" }
        }
    }
}
