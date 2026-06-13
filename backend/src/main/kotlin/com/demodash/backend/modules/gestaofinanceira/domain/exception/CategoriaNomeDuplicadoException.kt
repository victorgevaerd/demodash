package com.demodash.backend.modules.gestaofinanceira.domain.exception

import com.demodash.backend.common.exception.domain.ApiException
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import org.springframework.http.HttpStatus

class CategoriaNomeDuplicadoException(
    nome: String,
    tipo: TipoTransacao,
) : ApiException(
        message =
            "Já existe uma categoria '$nome' para o tipo '${tipo.name}' " +
                "(comparação sem distinção de maiúsculas/minúsculas).",
        httpStatus = HttpStatus.CONFLICT,
        errorCode = "CATEGORIA_NOME_DUPLICADO",
        userAction = "Escolha um nome diferente para a categoria.",
    )
