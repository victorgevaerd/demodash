package com.demodash.backend.common.exception

import org.springframework.http.HttpStatus

/**
 * Exceção base para todos os erros de negócio e de API controlados.
 */
abstract class ApiException(
    override val message: String,
    val httpStatus: HttpStatus,
    val errorCode: String,
    val userAction: String? = null,
) : RuntimeException(message)
