package com.demodash.backend.modules.gestaofinanceira.infrastructure.web.dto

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class RegistrarTransacaoRequest(
    @field:NotNull
    val tipo: TipoTransacao,
    @field:NotNull
    val categoria: CategoriaTransacao,
    @field:NotNull
    @field:DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
    @field:Digits(integer = 10, fraction = 2, message = "O valor deve ter no máximo 10 dígitos inteiros e 2 decimais.")
    val valor: BigDecimal,
    @field:NotBlank
    @field:Size(max = 255)
    val descricao: String,
    @field:NotNull
    @field:PastOrPresent
    val data: LocalDate,
    @field:Size(max = 500)
    val comprovanteUrl: String? = null,
    val gestaoId: UUID? = null,
)
