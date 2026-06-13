package com.demodash.backend.common.security.permissao

/**
 * Catálogo de permissões do sistema. Fonte única de verdade para:
 * - DB (via [com.demodash.backend.config.bootstrap.PermissionsBootstrapRunner])
 * - Frontend (via codegen Maven `gen-permissions-ts`)
 *
 * O [codigo] é derivado automaticamente de `"${modulo.name}:$acao"` — nenhum risco de typo
 * ou referência a módulo inexistente.
 *
 * TODO: quando vier o 2º enum cross-stack (ex.: StatusMembro, TipoTransacao), refatorar
 * para framework genérico Tier 2 com annotation @SharedWithFrontend(path = "..."). Ver CLAUDE.md.
 */
enum class Permissao(
    val modulo: Modulo,
    val acao: String,
    val sistema: Boolean,
    val acaoLabel: String,
) {
    USUARIO_CRIAR(Modulo.USUARIO, "CRIAR", true, "Criar usuários"),
    USUARIO_LISTAR(Modulo.USUARIO, "LISTAR", false, "Listar usuários"),
    USUARIO_EDITAR(Modulo.USUARIO, "EDITAR", true, "Editar usuários"),
    USUARIO_DESATIVAR(Modulo.USUARIO, "DESATIVAR", true, "Desativar usuários"),
    USUARIO_REENVIAR_ATIVACAO(Modulo.USUARIO, "REENVIAR_ATIVACAO", true, "Reenviar e-mail de ativação"),
    USUARIO_RESETAR_SENHA(Modulo.USUARIO, "RESETAR_SENHA", true, "Resetar senha de usuário"),
    USUARIO_LER_COMPLETO(Modulo.USUARIO, "LER_COMPLETO", false, "Ver dados completos de usuários"),
    USUARIO_ATRIBUIR_ROLE(Modulo.USUARIO, "ATRIBUIR_ROLE", true, "Atribuir perfis a usuários"),
    ROLE_CRIAR(Modulo.ROLE, "CRIAR", true, "Criar perfis"),
    ROLE_LISTAR(Modulo.ROLE, "LISTAR", false, "Listar perfis"),
    ROLE_EDITAR(Modulo.ROLE, "EDITAR", true, "Editar perfis"),
    ROLE_DELETAR(Modulo.ROLE, "DELETAR", true, "Excluir perfis"),
    PERMISSION_LISTAR(Modulo.PERMISSION, "LISTAR", false, "Listar permissões"),
    FINANCEIRO_REGISTRAR_ENTRADA(Modulo.FINANCEIRO, "REGISTRAR_ENTRADA", false, "Registrar entradas"),
    FINANCEIRO_REGISTRAR_SAIDA(Modulo.FINANCEIRO, "REGISTRAR_SAIDA", false, "Registrar saídas"),
    FINANCEIRO_LER_TUDO(Modulo.FINANCEIRO, "LER_TUDO", false, "Visualizar transações"),
    FINANCEIRO_EDITAR(Modulo.FINANCEIRO, "EDITAR", false, "Editar transações"),
    FINANCEIRO_DELETAR(Modulo.FINANCEIRO, "DELETAR", true, "Excluir transações"),
    FINANCEIRO_CATEGORIA_CRIAR(Modulo.FINANCEIRO, "CATEGORIA_CRIAR", false, "Criar categorias"),
    FINANCEIRO_CATEGORIA_EDITAR(Modulo.FINANCEIRO, "CATEGORIA_EDITAR", false, "Editar categorias"),
    FINANCEIRO_CATEGORIA_DELETAR(Modulo.FINANCEIRO, "CATEGORIA_DELETAR", true, "Excluir categorias"),
    CALENDARIO_LER(Modulo.CALENDARIO, "LER", false, "Visualizar eventos"),
    CALENDARIO_CRIAR(Modulo.CALENDARIO, "CRIAR", false, "Criar eventos"),
    CALENDARIO_EDITAR(Modulo.CALENDARIO, "EDITAR", false, "Editar eventos"),
    CALENDARIO_DELETAR(Modulo.CALENDARIO, "DELETAR", true, "Excluir eventos"),
    FREQUENCIA_REGISTRAR(Modulo.FREQUENCIA, "REGISTRAR", false, "Registrar presença em eventos"),
    FREQUENCIA_LER_TODOS(Modulo.FREQUENCIA, "LER_TODOS", false, "Ver frequência de todos os membros"),
    ;

    /** Código da permissão (ex.: `"USUARIO:CRIAR"`). Deriva do [modulo] e da [acao]. */
    val codigo: String get() = "${modulo.name}:$acao"

    companion object {
        fun byCodigo(codigo: String): Permissao? = entries.firstOrNull { it.codigo == codigo }
    }
}
