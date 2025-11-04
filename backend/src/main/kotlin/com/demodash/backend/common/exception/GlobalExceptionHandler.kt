package com.demodash.backend.common.exception

import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.core.env.Environment
import org.springframework.core.env.Profiles
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalExceptionHandler(
    private val env: Environment,
) : ResponseEntityExceptionHandler() {
    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    /**
     * Handler para exceções de negócio customizadas (ApiException).
     */
    @ExceptionHandler(ApiException::class)
    fun handleApiException(ex: ApiException): ResponseEntity<ApiErrorResponse> {
        if (log.isWarnEnabled) log.warn("Falha controlada [${ex.errorCode}]: ${ex.message}", ex)

        val errorResponse =
            ApiErrorResponse(
                status = ex.httpStatus,
                errorCode = ex.errorCode,
                message = ex.message,
                userAction = ex.userAction,
            )
        return ResponseEntity(errorResponse, ex.httpStatus)
    }

    /**
     * Handler para validação de @RequestBody (@Valid).
     */
    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val errorDetails =
            ex.bindingResult.fieldErrors.map {
                ValidationErrorDetail(field = it.field, message = it.defaultMessage ?: "Erro de validação")
            }
        val message = "A validação falhou para ${errorDetails.size} campo(s)."
        if (log.isWarnEnabled) log.warn("Falha de validação (body): $message - ${errorDetails.joinToString()}", ex)

        val errorResponse =
            ApiErrorResponse(
                status = HttpStatus.BAD_REQUEST,
                errorCode = "VALIDATION_ERROR",
                message = message,
                userAction = "Por favor, verifique os campos destacados e tente novamente.",
                details = errorDetails,
            )
        return ResponseEntity.status(errorResponse.statusCode).body(errorResponse)
    }

    /**
     * Handler para validação de @RequestParam, @PathVariable (@Validated).
     */
    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException): ResponseEntity<ApiErrorResponse> {
        val errorDetails =
            ex.constraintViolations.map {
                ValidationErrorDetail(
                    field = it.propertyPath.toString().substringAfterLast('.'),
                    message = it.message,
                )
            }
        val message = "A validação falhou para ${errorDetails.size} parâmetro(s)."
        if (log.isWarnEnabled) log.warn("Falha de validação (param): $message - ${errorDetails.joinToString()}", ex)

        val errorResponse =
            ApiErrorResponse(
                status = HttpStatus.BAD_REQUEST,
                errorCode = "VALIDATION_ERROR",
                message = message,
                userAction = "Por favor, verifique os dados enviados e tente novamente.",
                details = errorDetails,
            )
        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    /**
     * Handler para qualquer outra exceção não tratada.
     */
    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ApiErrorResponse> {
        val status = HttpStatus.INTERNAL_SERVER_ERROR
        if (log.isErrorEnabled) log.error("Erro interno não esperado [${ex.javaClass.simpleName}]: ${ex.message}", ex)

        val isProd = env.acceptsProfiles(Profiles.of("prod"))
        val safeDebugMessage = "Ocorreu um erro interno inesperado no servidor."
        val devDebugMessage = "Erro [${ex.javaClass.simpleName}]: ${ex.message}"
        val debugMessage = if (isProd) safeDebugMessage else devDebugMessage

        val errorResponse =
            ApiErrorResponse(
                status = status,
                errorCode = "INTERNAL_SERVER_ERROR",
                message = debugMessage,
                userAction = mapStatusToUserAction(status),
            )
        return ResponseEntity(errorResponse, status)
    }

    /**
     * Este método captura:
     * 1. Erros 500 genéricos (capturados pelo ExceptionHandler da classe base).
     * 2. Erros de framework (4xx) que não sobrescrevemos (ex: 405, 415, 404).
     */
    override fun handleExceptionInternal(
        ex: Exception,
        body: Any?,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        if (log.isErrorEnabled) log.error("Erro interceptado [${ex.javaClass.simpleName}]: ${ex.message}", ex)

        val isProd = env.acceptsProfiles(Profiles.of("prod"))
        val safeDebugMessage = "Ocorreu um erro interno inesperado no servidor."
        val devDebugMessage = "Erro [${ex.javaClass.simpleName}]: ${ex.message}"
        val debugMessage = if (isProd) safeDebugMessage else devDebugMessage

        val errorCode = mapExceptionToErrorName(ex, status)
        val userAction = mapStatusToUserAction(status)

        val errorResponse =
            ApiErrorResponse(
                statusCode = status.value(),
                errorCode = errorCode,
                message = debugMessage,
                userAction = userAction,
            )

        return ResponseEntity(errorResponse, headers, status)
    }

    /**
     * Helper para mapear exceções do Spring para 'errorNames' padronizados.
     */
    private fun mapExceptionToErrorName(
        ex: Exception,
        status: HttpStatusCode,
    ): String =
        when (ex) {
            is HttpMessageNotReadableException -> "INVALID_JSON_BODY"
            is MethodArgumentTypeMismatchException -> "INVALID_PATH_VARIABLE_TYPE"
            is NoHandlerFoundException -> "ENDPOINT_NOT_FOUND"
            is HttpRequestMethodNotSupportedException -> "METHOD_NOT_ALLOWED"
            is HttpMediaTypeNotSupportedException -> "UNSUPPORTED_MEDIA_TYPE"
            is MissingServletRequestParameterException -> "MISSING_REQUEST_PARAM"
            else -> status.asErrorName()
        }

    // Helper para converter HttpStatus em um nome de erro genérico
    private fun HttpStatusCode.asErrorName(): String =
        when (this) {
            is HttpStatus -> this.name
            else -> "UNHANDLED_FRAMEWORK_ERROR"
        }

    // Helper para mapear status para uma mensagem de usuário genérica
    private fun mapStatusToUserAction(status: HttpStatusCode): String =
        when (status) {
            HttpStatus.NOT_FOUND -> "O recurso solicitado não existe ou foi movido."
            HttpStatus.BAD_REQUEST -> "A solicitação não pôde ser processada. Verifique os dados enviados."
            HttpStatus.INTERNAL_SERVER_ERROR -> "Ocorreu um problema inesperado. Por favor, tente novamente mais tarde."
            else -> "Ocorreu um problema ao processar sua solicitação."
        }
}
