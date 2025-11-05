package com.demodash.backend.common.exception.dto

/**
 * DTO para detalhar um erro de validação de campo específico.
 * Serializado para: { "field": "email", "message": "O e-mail deve ser válido" }
 */
data class ValidationErrorDetail(
    val field: String,
    val message: String,
)
