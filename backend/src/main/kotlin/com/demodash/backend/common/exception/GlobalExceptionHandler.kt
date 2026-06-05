package com.demodash.backend.common.exception

import com.demodash.backend.common.exception.domain.ApiException
import com.demodash.backend.common.exception.dto.ApiErrorResponse
import com.demodash.backend.common.exception.dto.ValidationErrorDetail
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.core.env.Environment
import org.springframework.core.env.Profiles
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.mail.MailException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import org.springframework.security.authentication.InternalAuthenticationServiceException
import org.springframework.security.authentication.LockedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.web.HttpMediaTypeNotAcceptableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingPathVariableException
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
     * Captura erros de credenciais inválidas (Utilizador não existe ou palavra-passe errada).
     */
    @ExceptionHandler(value = [BadCredentialsException::class, UsernameNotFoundException::class])
    fun handleBadCredentials(ex: BadCredentialsException): ResponseEntity<ApiErrorResponse> {
        if (log.isWarnEnabled) {
            log.warn(
                "Falha de autenticação [${ex.javaClass.simpleName}]: Credenciais incorretas ou inexistentes.",
                ex,
            )
        }

        val errorResponse =
            ApiErrorResponse(
                status = HttpStatus.UNAUTHORIZED,
                errorCode = "INVALID_CREDENTIALS",
                message = "O email ou a palavra-passe introduzidos estão incorretos.",
                userAction = "Por favor, verifique os seus dados de acesso e tente novamente.",
            )
        return ResponseEntity.status(errorResponse.statusCode).body(errorResponse)
    }

    /**
     * Captura sessões cujo usuário foi removido do banco após a autenticação.
     * Lançada pelo UsuarioController.getMe quando findByEmail retorna null apesar do
     * SecurityContext conter um principal. Retorna 401 para forçar re-autenticação.
     */
    @ExceptionHandler(AuthenticationCredentialsNotFoundException::class)
    fun handleAuthenticationCredentialsNotFound(
        ex: AuthenticationCredentialsNotFoundException,
    ): ResponseEntity<ApiErrorResponse> {
        if (log.isWarnEnabled) {
            log.warn("Sessão inválida [${ex.javaClass.simpleName}]: ${ex.message}", ex)
        }

        val errorResponse =
            ApiErrorResponse(
                status = HttpStatus.UNAUTHORIZED,
                errorCode = "UNAUTHORIZED",
                message = "Sua sessão expirou ou o acesso foi revogado.",
                userAction = "Por favor, realize o login novamente para continuar.",
            )
        return ResponseEntity.status(errorResponse.statusCode).body(errorResponse)
    }

    /**
     * Captura erros internos no serviço de autenticação (ex: falha de DB no login).
     */
    @ExceptionHandler(InternalAuthenticationServiceException::class)
    fun handleInternalAuthServiceException(
        ex: InternalAuthenticationServiceException,
    ): ResponseEntity<ApiErrorResponse> {
        if (log.isErrorEnabled) log.error("Erro interno no serviço de autenticação", ex)

        val status = HttpStatus.INTERNAL_SERVER_ERROR
        val errorResponse =
            ApiErrorResponse(
                status = status,
                errorCode = "AUTH_SERVICE_ERROR",
                message = "Ocorreu um erro interno ao tentar processar a sua autenticação.",
                userAction = "Por favor, tente novamente mais tarde. Se o problema persistir, contacte o suporte.",
            )
        return ResponseEntity.status(status).body(errorResponse)
    }

    /**
     * Captura erros de conta bloqueada ou desativada.
     */
    @ExceptionHandler(value = [LockedException::class, DisabledException::class])
    fun handleAccountStatus(ex: AuthenticationException): ResponseEntity<ApiErrorResponse> {
        if (log.isWarnEnabled) log.warn("Acesso negado: Conta restrita [${ex.javaClass.simpleName}]", ex)

        val errorResponse =
            ApiErrorResponse(
                status = HttpStatus.FORBIDDEN,
                errorCode = "ACCOUNT_RESTRICTED",
                message = "A sua conta está temporariamente bloqueada ou desativada.",
                userAction = "Para sua segurança, a conta foi suspensa. Por favor, contacte o suporte técnico.",
            )
        return ResponseEntity.status(errorResponse.statusCode).body(errorResponse)
    }

    /**
     * Captura AccessDeniedException lançada por @PreAuthorize (method security).
     * O ExceptionTranslationFilter não intercepta exceções de dentro do dispatch do Spring MVC,
     * então o handler precisa estar aqui para retornar 403 corretamente.
     */
    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<ApiErrorResponse> {
        if (log.isWarnEnabled) log.warn("Acesso negado [${ex.javaClass.simpleName}]: ${ex.message}", ex)
        val errorResponse =
            ApiErrorResponse(
                status = HttpStatus.FORBIDDEN,
                errorCode = "ACCESS_DENIED",
                message = "Você não tem permissão para acessar este recurso.",
                userAction = "Você não tem as permissões necessárias para esta operação.",
            )
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse)
    }

    /**
     * Captura falhas síncronas de envio SMTP (SmtpEmailSender).
     * Usada em flows onde o email é parte crítica do fluxo (ex: reenviar ativação, reset de senha).
     */
    @ExceptionHandler(MailException::class)
    fun handleMailException(ex: MailException): ResponseEntity<ApiErrorResponse> {
        if (log.isErrorEnabled) log.error("Falha no envio de email [${ex.javaClass.simpleName}]: ${ex.message}", ex)

        val isProd = env.acceptsProfiles(Profiles.of("prod"))
        val message =
            if (isProd) {
                "Falha no envio de email."
            } else {
                "Falha no envio de email [${ex.javaClass.simpleName}]: ${ex.message}"
            }

        val status = HttpStatus.SERVICE_UNAVAILABLE
        val errorResponse =
            ApiErrorResponse(
                status = status,
                errorCode = "EMAIL_ENVIO_FALHOU",
                message = message,
                userAction =
                    "O serviço de email está temporariamente indisponível. " +
                        "Por favor, tente novamente em alguns minutos.",
            )
        return ResponseEntity.status(status).body(errorResponse)
    }

    /**
     * Handler para exceções de negócio customizadas (ApiException).
     */
    @ExceptionHandler(ApiException::class)
    fun handleApiException(ex: ApiException): ResponseEntity<ApiErrorResponse> {
        if (log.isWarnEnabled) log.warn("Falha controlada [${ex.errorCode}]: ${ex.message}", ex)
        val details = ex.details?.map { ValidationErrorDetail(field = it.key, message = it.value) }

        val errorResponse =
            ApiErrorResponse(
                status = ex.httpStatus,
                errorCode = ex.errorCode,
                message = ex.message,
                userAction = ex.userAction,
                details = details,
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
                errorCode = status.name,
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
        if (log.isErrorEnabled) {
            log.error(
                "Erro de framework [${ex.javaClass.simpleName}] com status [$status]: ${ex.message}",
                ex,
            )
        }

        val errorCode = mapExceptionToErrorName(ex, status)
        val message = mapStatusToMessage(status, ex)
        val userAction = mapStatusToUserAction(status)

        val errorResponse =
            ApiErrorResponse(
                statusCode = status.value(),
                errorCode = errorCode,
                message = message,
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
            is HttpMessageNotReadableException -> "INVALID_REQUEST_BODY"
            is MethodArgumentTypeMismatchException -> "INVALID_PARAMETER_TYPE"
            is MissingPathVariableException -> "MISSING_PATH_VARIABLE"
            is MissingServletRequestParameterException -> "MISSING_REQUEST_PARAMETER"
            is NoHandlerFoundException -> "ENDPOINT_NOT_FOUND"
            is HttpRequestMethodNotSupportedException -> "METHOD_NOT_ALLOWED"
            is HttpMediaTypeNotSupportedException -> "UNSUPPORTED_MEDIA_TYPE"
            is HttpMediaTypeNotAcceptableException -> "NOT_ACCEPTABLE_MEDIA_TYPE"
            else -> if (status is HttpStatus) status.name else "FRAMEWORK_ERROR"
        }

    /**
     * Helper para mapear status para uma mensagem técnica (para o desenvolvedor).
     */
    private fun mapStatusToMessage(
        status: HttpStatusCode,
        ex: Exception,
    ): String =
        when (status) {
            HttpStatus.NOT_FOUND -> {
                "O recurso solicitado não foi encontrado. Nenhum handler mapeado para a URL e método."
            }

            HttpStatus.BAD_REQUEST -> {
                if (ex is HttpMessageNotReadableException && ex.cause != null) {
                    "A requisição não pôde ser lida. Causa provável: ${ex.cause?.message}"
                } else {
                    "A requisição está malformada, contém sintaxe inválida ou parâmetros incorretos."
                }
            }

            HttpStatus.METHOD_NOT_ALLOWED -> {
                "O método HTTP (${(ex as? HttpRequestMethodNotSupportedException)?.method}) não é suportado para este recurso."
            }

            HttpStatus.UNSUPPORTED_MEDIA_TYPE -> {
                "O tipo de mídia (Content-Type) da requisição não é suportado por este endpoint."
            }

            HttpStatus.NOT_ACCEPTABLE -> {
                "O servidor não pode gerar uma resposta com o tipo de mídia solicitado no cabeçalho 'Accept'."
            }

            HttpStatus.INTERNAL_SERVER_ERROR -> {
                "Ocorreu um erro interno inesperado no servidor. O erro foi registrado para análise."
            }

            else -> {
                "Ocorreu um erro de framework não catalogado ao processar a requisição: ${ex.javaClass.simpleName}"
            }
        }

    /**
     * Helper para mapear status para uma mensagem de ação (para o usuário final).
     */
    private fun mapStatusToUserAction(status: HttpStatusCode): String =
        when (status) {
            HttpStatus.NOT_FOUND -> {
                "Verifique se a URL está correta. Se estiver, o recurso que você está tentando acessar não existe ou foi movido."
            }

            HttpStatus.BAD_REQUEST -> {
                "Por favor, revise os dados enviados em sua solicitação e tente novamente. Verifique se falta algum campo obrigatório ou se os tipos de dados estão corretos."
            }

            HttpStatus.METHOD_NOT_ALLOWED -> {
                "Esta ação não é permitida para o recurso solicitado. Consulte a documentação da API para verificar os métodos HTTP válidos."
            }

            HttpStatus.UNSUPPORTED_MEDIA_TYPE -> {
                "O formato dos dados enviados (como JSON, XML, etc.) não é aceito. Verifique o cabeçalho 'Content-Type' da sua requisição."
            }

            HttpStatus.NOT_ACCEPTABLE -> {
                "Não podemos fornecer uma resposta no formato que você solicitou. Verifique o cabeçalho 'Accept' da sua requisição."
            }

            HttpStatus.INTERNAL_SERVER_ERROR -> {
                "Ocorreu um problema inesperado em nossos sistemas. Nossa equipe já foi notificada. Por favor, tente novamente mais tarde."
            }

            else -> {
                "Ocorreu um problema ao processar sua solicitação. Se o erro persistir, entre em contato com o suporte."
            }
        }
}
