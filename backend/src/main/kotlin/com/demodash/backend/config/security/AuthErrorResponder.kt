package com.demodash.backend.config.security

import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component

@Component
class AuthErrorResponder(
    private val objectMapper: ObjectMapper,
) {
    fun respond(
        response: HttpServletResponse,
        status: HttpStatus,
        message: String,
        userAction: String?,
    ) = respond(response, status, status.name, message, userAction)

    fun respond(
        response: HttpServletResponse,
        status: HttpStatus,
        errorCode: String,
        message: String,
        userAction: String?,
    ) {
        response.status = status.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE

        val errorResponse =
            ApiErrorResponse(
                status = status,
                errorCode = errorCode,
                message = message,
                userAction = userAction,
            )

        objectMapper.writeValue(response.writer, errorResponse)
    }
}
