package com.demodash.backend.common.exception

import com.demodash.backend.common.exception.domain.BusinessRuleException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.config.security.AuthErrorResponder
import com.demodash.backend.config.security.JsonAccessDeniedHandler
import com.demodash.backend.config.security.JsonAuthenticationEntryPoint
import com.demodash.backend.config.security.SecurityConfig
import com.demodash.backend.config.security.dto.SecurityProperties
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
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
@WithMockUser
@EnableConfigurationProperties(SecurityProperties::class)
@ContextConfiguration(
    classes = [
        TestController::class,
        GlobalExceptionHandler::class,
        SecurityConfig::class,
        JsonAuthenticationEntryPoint::class,
        JsonAccessDeniedHandler::class,
        AuthErrorResponder::class,
    ],
)
class GlobalExceptionHandlerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    // SecurityConfig define daoAuthenticationProvider(userDetailsService, ...) como @Bean,
    // portanto o contexto @WebMvcTest precisa de um UserDetailsService para satisfazer a dependência.
    @MockitoBean
    private lateinit var userDetailsService: UserDetailsService

    @Test
    @DisplayName("Deve retornar 404 (RESOURCE_NOT_FOUND) para exceção de negócio")
    fun `deve retornar 404 com RESOURCE_NOT_FOUND para excecao customizada`() {
        mockMvc
            .perform(get("/test/not-found"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error_code").value("RESOURCE_NOT_FOUND"))
            .andExpect(jsonPath("$.message").value("Recurso 'Item' com identificador '123' não foi encontrado."))
            .andExpect(
                jsonPath("$.user_action").value("O item que você está tentando acessar não existe ou foi movido."),
            )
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
                    .value(
                        "Ocorreu um problema inesperado em nossos sistemas. Nossa equipe já foi notificada. Por favor, tente novamente mais tarde.",
                    ),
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
                    .value("O método HTTP (GET) não é suportado para este recurso."),
            ).andExpect(
                jsonPath(
                    "$.user_action",
                ).value(
                    "Esta ação não é permitida para o recurso solicitado. Consulte a documentação da API para verificar os métodos HTTP válidos.",
                ),
            )
    }

    @Test
    @DisplayName("Deve retornar 404 (ENDPOINT_NOT_FOUND) para rota inexistente")
    fun `deve retornar 404 com ENDPOINT_NOT_FOUND para rota inexistente`() {
        mockMvc
            .perform(get("/api/rota-que-nao-existe"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error_code").value("ENDPOINT_NOT_FOUND"))
            .andExpect(
                jsonPath("$.message")
                    .value("O recurso solicitado não foi encontrado. Nenhum handler mapeado para a URL e método."),
            ).andExpect(
                jsonPath(
                    "$.user_action",
                ).value(
                    "Verifique se a URL está correta. Se estiver, o recurso que você está tentando acessar não existe ou foi movido.",
                ),
            )
    }

    @Test
    @DisplayName("Deve retornar 400 (INVALID_REQUEST_BODY) para JSON malformado")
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
            .andExpect(jsonPath("$.error_code").value("INVALID_REQUEST_BODY"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "A requisição não pôde ser lida. Causa provável: ",
                    ),
                ),
            ).andExpect(
                jsonPath("$.user_action")
                    .value(
                        "Por favor, revise os dados enviados em sua solicitação e tente novamente. Verifique se falta algum campo obrigatório ou se os tipos de dados estão corretos.",
                    ),
            )
    }

    @Test
    @DisplayName("Deve retornar 400 (INVALID_PARAMETER_TYPE) para tipo errado na URL")
    fun `deve retornar 400 para MethodArgumentTypeMismatchException`() {
        mockMvc
            .perform(get("/test/type-mismatch/abc"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("INVALID_PARAMETER_TYPE"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "A requisição está malformada, contém sintaxe inválida ou parâmetros incorretos.",
                    ),
                ),
            ).andExpect(
                jsonPath("$.user_action")
                    .value(
                        "Por favor, revise os dados enviados em sua solicitação e tente novamente. Verifique se falta algum campo obrigatório ou se os tipos de dados estão corretos.",
                    ),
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
                        "O tipo de mídia (Content-Type) da requisição não é suportado por este endpoint.",
                    ),
                ),
            ).andExpect(
                jsonPath(
                    "$.user_action",
                ).value(
                    "O formato dos dados enviados (como JSON, XML, etc.) não é aceito. Verifique o cabeçalho 'Content-Type' da sua requisição.",
                ),
            )
    }

    @Test
    @DisplayName("Deve retornar 400 (MISSING_REQUEST_PARAMETER) para parâmetro obrigatório faltando")
    fun `deve retornar 400 para MissingServletRequestParameterException`() {
        mockMvc
            .perform(get("/test/missing-param"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error_code").value("MISSING_REQUEST_PARAMETER"))
            .andExpect(
                jsonPath(
                    "$.message",
                    containsString(
                        "A requisição está malformada, contém sintaxe inválida ou parâmetros incorretos.",
                    ),
                ),
            ).andExpect(
                jsonPath("$.user_action")
                    .value(
                        "Por favor, revise os dados enviados em sua solicitação e tente novamente. Verifique se falta algum campo obrigatório ou se os tipos de dados estão corretos.",
                    ),
            )
    }
}
