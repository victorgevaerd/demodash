package com.demodash.backend.common.security.permissao

/**
 * Módulos funcionais do sistema. O [name] do enum é a chave de módulo usada em
 * [Permissao.codigo] (`"MODULO:ACAO"`) e gerado no frontend (`permissions.generated.ts`).
 *
 * Para adicionar um módulo: basta incluir a entrada aqui e referenciar em [Permissao].
 */
enum class Modulo(
    val label: String,
) {
    USUARIO("Usuários"),
    ROLE("Perfis"),
    PERMISSION("Permissões"),
    FINANCEIRO("Gestão Financeira"),
    CALENDARIO("Calendário"),
    TRANSPARENCIA("Transparência"),
}
