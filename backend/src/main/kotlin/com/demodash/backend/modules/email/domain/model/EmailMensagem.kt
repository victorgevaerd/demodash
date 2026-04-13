package com.demodash.backend.modules.email.domain.model

data class EmailMensagem(
    val para: String,
    val assunto: String,
    val corpo: String,
) {
    init {
        require(para.isNotBlank()) { "'para' não pode ser vazio" }
        require(para.contains("@")) { "'para' deve ser um endereço de email válido" }
        require(assunto.isNotBlank()) { "'assunto' não pode ser vazio" }
        require(corpo.isNotBlank()) { "'corpo' não pode ser vazio" }
    }
}
