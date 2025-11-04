package com.demodash.backend.common.exception

import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/** DTO de Teste para simular falhas de validação */
data class TestValidationDto(
    @field:NotBlank(message = "O nome é obrigatório")
    val name: String,
    @field:Email(message = "O e-mail é inválido")
    val email: String?,
)

/** Controller de Teste que lança todas as exceções que queremos testar */
@RestController
@Validated
class TestController {
    // Testa @Valid em @RequestBody (MethodArgumentNotValidException)
    @PostMapping("/test/validation", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun testValidation(
        @Valid @RequestBody dto: TestValidationDto,
    ) {
    }

    // Testa @ExceptionHandler(ConstraintViolationException::class)
    @GetMapping("/test/param-validation")
    fun testParamValidation(
        @RequestParam @Email(message = "E-mail com formato inválido") email: String,
    ) {
    }

    // Testa ApiException (ResourceNotFoundException)
    @GetMapping("/test/not-found")
    fun testNotFound(): Unit = throw ResourceNotFoundException("Item", 123)

    // Testa ApiException (BusinessRuleException)
    @GetMapping("/test/business-rule")
    fun testBusinessRule(): Unit = throw BusinessRuleException("Regra falhou", "Tente mais tarde")

    // Testa Erro 500 genérico (NPE)
    @GetMapping("/test/internal-error")
    fun testInternalError(): Unit = throw NullPointerException("Erro 500 simulado")

    // Testa Erro 405 (MethodNotAllowed)
    @PostMapping("/test/method-not-allowed")
    fun testMethodPost() {
    }

    // Testa MethodArgumentTypeMismatchException
    @GetMapping("/test/type-mismatch/{id}")
    fun testTypeMismatch(
        @PathVariable id: Long,
    ) {
    }

    // Testa MissingServletRequestParameterException
    @GetMapping("/test/missing-param")
    fun testMissingParam(
        @RequestParam query: String,
    ) {
    }
}

@WebMvcTest
@ContextConfiguration(
    classes = [
        TestController::class,
        GlobalExceptionHandler::class,
    ],
)
@ActiveProfiles("dev")
class GlobalExceptionHandlerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    @DisplayName("Deve retornar 404 (RESOURCE_NOT_FOUND) para exceção de negócio")
    fun `deve retornar 404 com RESOURCE_NOT_FOUND para excecao customizada`() {
        mockMvc
            .perform(get("/test/not-found"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error_code").value("RESOURCE_NOT_FOUND"))
            .andExpect(jsonPath("$.message").value("Recurso 'Item' com identificador '123' não foi encontrado."))
    }

    @Test
    @DisplayName("Deve retornar 422 (BUSINESS_RULE_VIOLATION) para exceção de negócio")
    fun `deve retornar 422 com BUSINESS_RULE_VIOLATION para excecao customizada`() {
        mockMvc
            .perform(get("/test/business-rule"))
            .andExpect(status().isUnprocessableEntity)
            .andExpect(jsonPath("$.error_code").value("BUSINESS_RULE_VIOLATION"))
            .andExpect(jsonPath("$.message").value("Regra falhou"))
            .andExpect(jsonPath("$.user_action").value("Tente mais tarde"))
    }

    @Test
    @DisplayName("Deve retornar 400 (VALIDATION_ERROR) com 'details' ao falhar @Valid")
    fun `deve retornar 400 com detalhes de VALIDATION_ERROR para @Valid`() {
        val invalidJson = """
            { "name": "", "email": "nao-e-um-email" }
        """

        mockMvc
            .perform(
                post("/test/validation")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidJson),
            ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.user_action").value("Por favor, verifique os campos destacados e tente novamente."))
            .andExpect(jsonPath("$.details").isArray)
            .andExpect(jsonPath("$.details.length()").value(2))
            .andExpect(jsonPath("$.details[?(@.field == 'name')].message").value("O nome é obrigatório"))
            .andExpect(jsonPath("$.details[?(@.field == 'email')].message").value("O e-mail é inválido"))
    }

    @Test
    @DisplayName("Deve retornar 400 (VALIDATION_ERROR) com 'details' ao falhar @RequestParam")
    fun `deve retornar 400 para ConstraintViolationException de @RequestParam`() {
        mockMvc
            .perform(
                get("/test/param-validation")
                    .param("email", "email-invalido.com"),
            ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.user_action").value("Por favor, verifique os dados enviados e tente novamente."))
            .andExpect(jsonPath("$.details").isArray)
            .andExpect(jsonPath("$.details.length()").value(1))
            .andExpect(jsonPath("$.details[0].field").value("email"))
            .andExpect(jsonPath("$.details[0].message").value("E-mail com formato inválido"))
    }

    @Test
    @DisplayName("Deve retornar 500 (INTERNAL_SERVER_ERROR) para exceções não tratadas (NPE)")
    fun `deve retornar 500 com INTERNAL_SERVER_ERROR para excecoes nao tratadas`() {
        mockMvc
            .perform(get("/test/internal-error"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.error_code").value("INTERNAL_SERVER_ERROR"))
            .andExpect(jsonPath("$.message").value("Erro [NullPointerException]: Erro 500 simulado"))
            .andExpect(
                jsonPath("$.user_action")
                    .value("Ocorreu um problema inesperado. Por favor, tente novamente mais tarde."),
            )
    }

    @Test
    @DisplayName("Deve retornar 405 (METHOD_NOT_ALLOWED) para método HTTP errado")
    fun `deve retornar 405 com METHOD_NOT_ALLOWED para metodo HTTP errado`() {
        mockMvc
            .perform(get("/test/method-not-allowed"))
            .andExpect(status().isMethodNotAllowed)
            .andExpect(jsonPath("$.error_code").value("METHOD_NOT_ALLOWED"))
            .andExpect(
                jsonPath("$.message")
                    .value("Erro [HttpRequestMethodNotSupportedException]: Request method 'GET' is not supported"),
            )
    }

    @Test
    @DisplayName("Deve retornar 404 (ENDPOINT_NOT_FOUND) para rota inexistente")
    fun `deve retornar 404 com ENDPOINT_NOT_FOUND para rota inexistente`() {
        mockMvc
            .perform(get("/api/rota-que-nao-existe"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error_code").value("ENDPOINT_NOT_FOUND"))
            .andExpect(jsonPath("$.user_action").value("O recurso solicitado não existe ou foi movido."))
            .andExpect(
                jsonPath("$.message")
                    .value("Erro [NoHandlerFoundException]: No endpoint GET /api/rota-que-nao-existe."),
            )
    }

    @Test
    @DisplayName("Deve retornar 400 (INVALID_JSON_BODY) para JSON malformado")
    fun `deve retornar 400 para HttpMessageNotReadableException`() {
        val malformedJson = """
            { "name": "Teste", "email": "teste@teste.com" // <-- vírgula faltando
        """

        mockMvc
            .perform(
                post("/test/validation")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(malformedJson),
            ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("INVALID_JSON_BODY"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "Erro [HttpMessageNotReadableException]: JSON parse error: Unexpected character ('/' (code 47)): maybe a (non-standard) comment? (not recognized as one since Feature 'ALLOW_COMMENTS' not enabled for parser)",
                    ),
                ),
            ).andExpect(
                jsonPath("$.user_action")
                    .value("A solicitação não pôde ser processada. Verifique os dados enviados."),
            )
    }

    @Test
    @DisplayName("Deve retornar 400 (INVALID_PATH_VARIABLE_TYPE) para tipo errado na URL")
    fun `deve retornar 400 para MethodArgumentTypeMismatchException`() {
        mockMvc
            .perform(get("/test/type-mismatch/abc"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("INVALID_PATH_VARIABLE_TYPE"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "Erro [MethodArgumentTypeMismatchException]: Method parameter 'id': Failed to convert value of type 'java.lang.String' to required type 'long'; For input string: \"abc\"",
                    ),
                ),
            ).andExpect(
                jsonPath("$.user_action")
                    .value("A solicitação não pôde ser processada. Verifique os dados enviados."),
            )
    }

    @Test
    @DisplayName("Deve retornar 415 (UNSUPPORTED_MEDIA_TYPE) para Content-Type errado")
    fun `deve retornar 415 para HttpMediaTypeNotSupportedException`() {
        mockMvc
            .perform(
                post("/test/validation")
                    .contentType(MediaType.APPLICATION_XML)
                    .content("<xml>data</xml>"),
            ).andExpect(status().isUnsupportedMediaType) // 415
            .andExpect(jsonPath("$.error_code").value("UNSUPPORTED_MEDIA_TYPE"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "Erro [HttpMediaTypeNotSupportedException]: Content-Type 'application/xml' is not supported",
                    ),
                ),
            ).andExpect(jsonPath("$.user_action").value("Ocorreu um problema ao processar sua solicitação."))
    }

    @Test
    @DisplayName("Deve retornar 400 (MISSING_REQUEST_PARAM) para parâmetro obrigatório faltando")
    fun `deve retornar 400 para MissingServletRequestParameterException`() {
        mockMvc
            .perform(get("/test/missing-param"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("MISSING_REQUEST_PARAM"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "Erro [MissingServletRequestParameterException]: Required request parameter 'query' for method parameter type String is not present",
                    ),
                ),
            ).andExpect(
                jsonPath("$.user_action")
                    .value("A solicitação não pôde ser processada. Verifique os dados enviados."),
            )
    }
}
