package com.demodash.backend

import com.demodash.backend.annotation.IntegrationTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate

@IntegrationTest
abstract class BaseIntegrationTest {
    @Autowired
    protected lateinit var restTemplate: TestRestTemplate
}
