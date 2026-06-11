package com.demodash.backend.modules.gestaofinanceira.domain.model

import java.math.BigDecimal

/**
 * Projeção bruta de uma query agrupada por ano/mês, usada internamente pela camada de
 * aplicação para montar [TotalMensal] (merge entradas/saídas) e [PontoSerie] (zero-fill).
 */
data class PontoMensalBruto(
    val ano: Int,
    val mes: Int,
    val total: BigDecimal,
)
