package com.demodash.backend.common.security.permissao

/**
 * Catálogo de permissões do sistema. Fonte única de verdade para:
 * - DB (via [com.demodash.backend.config.bootstrap.PermissionsBootstrapRunner])
 * - Frontend (via codegen Maven `gen-permissions-ts`)
 *
 * TODO: quando vier o 2º enum cross-stack (ex.: StatusMembro, TipoTransacao), refatorar
 * para framework genérico Tier 2 com annotation @SharedWithFrontend(path = "..."). Ver CLAUDE.md.
 */
enum class Permissao(
    val codigo: String,
    val sistema: Boolean,
    val modulo: String,
    val moduloLabel: String,
    val acaoLabel: String,
) {
    USUARIO_CRIAR("USUARIO:CRIAR", true, "USUARIO", "Usuários", "Criar usuários"),
    USUARIO_LISTAR("USUARIO:LISTAR", false, "USUARIO", "Usuários", "Listar usuários"),
    USUARIO_EDITAR("USUARIO:EDITAR", true, "USUARIO", "Usuários", "Editar usuários"),
    USUARIO_DESATIVAR("USUARIO:DESATIVAR", true, "USUARIO", "Usuários", "Desativar usuários"),
    USUARIO_REENVIAR_ATIVACAO("USUARIO:REENVIAR_ATIVACAO", true, "USUARIO", "Usuários", "Reenviar e-mail de ativação"),
    USUARIO_RESETAR_SENHA("USUARIO:RESETAR_SENHA", true, "USUARIO", "Usuários", "Resetar senha de usuário"),
    USUARIO_LER_COMPLETO("USUARIO:LER_COMPLETO", false, "USUARIO", "Usuários", "Ver dados completos de usuários"),
    ROLE_CRIAR("ROLE:CRIAR", true, "ROLE", "Perfis", "Criar perfis"),
    ROLE_LISTAR("ROLE:LISTAR", false, "ROLE", "Perfis", "Listar perfis"),
    ROLE_EDITAR("ROLE:EDITAR", true, "ROLE", "Perfis", "Editar perfis"),
    ROLE_DELETAR("ROLE:DELETAR", true, "ROLE", "Perfis", "Excluir perfis"),
    PERMISSION_LISTAR("PERMISSION:LISTAR", false, "PERMISSION", "Permissões", "Listar permissões"),
    FINANCEIRO_REGISTRAR_ENTRADA(
        "FINANCEIRO:REGISTRAR_ENTRADA",
        false,
        "FINANCEIRO",
        "Gestão Financeira",
        "Registrar entradas",
    ),
    FINANCEIRO_REGISTRAR_SAIDA(
        "FINANCEIRO:REGISTRAR_SAIDA",
        false,
        "FINANCEIRO",
        "Gestão Financeira",
        "Registrar saídas",
    ),
    FINANCEIRO_LER_TUDO("FINANCEIRO:LER_TUDO", false, "FINANCEIRO", "Gestão Financeira", "Visualizar transações"),
    FINANCEIRO_EDITAR("FINANCEIRO:EDITAR", false, "FINANCEIRO", "Gestão Financeira", "Editar transações"),
    FINANCEIRO_DELETAR("FINANCEIRO:DELETAR", true, "FINANCEIRO", "Gestão Financeira", "Excluir transações"),
    ;

    companion object {
        fun byCodigo(codigo: String): Permissao? = entries.firstOrNull { it.codigo == codigo }
    }
}
