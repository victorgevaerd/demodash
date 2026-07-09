# DeMoDash — Backend

API do DeMoDash, construída com **Spring Boot** e **Kotlin**, seguindo arquitetura hexagonal (Ports & Adapters) com vertical slicing por módulo.

> Para uma visão geral do projeto e o setup completo do monorepo, veja o [README raiz](../README.md).

## Stack

- **Kotlin 2.1** sobre **Java 21**
- **Spring Boot 3.5**
- **PostgreSQL 17** com **Liquibase** para versionamento do schema
- **QueryDSL** para queries type-safe
- **MapStruct** para mapeamento entidade ↔ DTO
- **Argon2id** (Bouncy Castle) para hash de senhas
- **Spring Session** persistida em JDBC (sessão em cookie, timeout de 2 horas)

## Pré-requisitos

- **JDK 21**
- **Docker** — necessário para o PostgreSQL/Mailpit locais e para os testes de integração (Testcontainers)

## Configuração

As configurações locais são lidas de um arquivo `.env` (ignorado pelo Git):

```bash
cp .env.example .env
```

O [`.env.example`](.env.example) é a fonte detalhada de todas as variáveis. As principais:

| Variável | Descrição |
|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_PORT`, `POSTGRES_HOST` | Conexão com o banco. Têm padrão no `compose.yaml`. |
| `APP_SERVER_PORT` | Porta HTTP da aplicação (padrão `8080`). |
| `SPRING_PROFILES_ACTIVE` | Perfil ativo — `dev` (local) ou `prod`. |
| `APP_MAIL_*` | Configuração de e-mail (SMTP / Resend). Em `dev`, aponta para o Mailpit local. |
| `BOOTSTRAP_ADMIN_*` | Usuário administrador criado na primeira inicialização (veja abaixo). |

Perfis Spring disponíveis: **`dev`** (padrão local) e **`prod`**.

## Rodando

Primeiro suba a infraestrutura local (a partir da **raiz** do repositório):

```bash
docker compose up -d   # PostgreSQL 17 + Mailpit
```

Depois, a partir de `backend/`:

```bash
./mvnw spring-boot:run
```

A API sobe em [http://localhost:8080](http://localhost:8080).

### Usuário administrador (bootstrap)

Na **primeira inicialização**, se nenhum superusuário existir, um administrador é criado automaticamente a partir das variáveis `BOOTSTRAP_ADMIN_*`. O processo é idempotente (se o admin já existir, as variáveis são ignoradas) e a senha nunca é registrada em log. Configure ao menos `BOOTSTRAP_ADMIN_EMAIL` e `BOOTSTRAP_ADMIN_PASSWORD` no `.env` para conseguir fazer o primeiro login.

## Testes

| Comando | Descrição |
|---|---|
| `./mvnw test` | Testes unitários (H2 em memória) |
| `./mvnw verify` | Unitários + integração (Testcontainers com PostgreSQL — requer Docker) |

Os testes de integração são anotados com `@IntegrationTest`.

## Lint (ktlint)

```bash
./mvnw antrun:run@ktlint-check    # verifica o estilo
./mvnw antrun:run@ktlint-format   # aplica a formatação
```

## Arquitetura

Arquitetura hexagonal (Ports & Adapters) com vertical slicing: cada feature é um módulo autocontido.

```
src/main/kotlin/com/demodash/backend/
├── modules/              # Fatias verticais por feature, cada uma com:
│   ├── application/
│   │   ├── port/          # Portas de entrada — interfaces de casos de uso (chamadas por controllers)
│   │   └── impl/          # Implementações dos casos de uso
│   ├── domain/
│   │   ├── model/         # Entidades e value objects
│   │   └── port/          # Portas de saída — interfaces de repositório e serviços
│   └── infrastructure/
│       ├── persistence/   # Entidades JPA, adaptadores de repositório
│       ├── security/      # UserDetailsService, etc.
│       ├── web/           # Controllers REST, DTOs, mappers
│       └── mail/          # Adaptadores de e-mail (apenas no módulo email)
├── common/              # Transversais: exceções, GlobalExceptionHandler, DTOs compartilhados
├── config/              # Config Spring transversal e classes @ConfigurationProperties
└── DeMoDashBackendApplication.kt
```

**Convenções-chave:**

- `domain/port/` concentra as portas de saída (repositórios, serviços), implementadas em `infrastructure/`.
- `application/port/` concentra as portas de entrada (casos de uso), implementadas em `application/impl/`.
- Casos de uso em `application/` dependem apenas de interfaces de `domain/` — nunca de JPA diretamente.
- Classes `@ConfigurationProperties` transversais ficam em `config/`, não nos módulos.
- Todas as tabelas da aplicação vivem em um schema PostgreSQL dedicado (`demodash`), não em `public`.

**Módulos atuais:** `auth`, `usuario`, `role`, `ativacao`, `reset_senha`, `membro`, `frequencia`, `calendario`, `gestaofinanceira`, `status`, `email`.

## Padrão de resposta de erro da API

Todos os erros seguem este JSON, produzido pelo `GlobalExceptionHandler`:

```json
{
  "status_code": 400,
  "error_code": "NOME_DO_ERRO",
  "message": "O campo 'email' falhou na validação 'NotBlank'.",
  "user_action": "Por favor, verifique os campos destacados e tente novamente.",
  "details": [{ "field": "email", "message": "Formato inválido." }]
}
```

Hierarquia de exceções: `AppBaseException` → `RecursoNaoEncontradoException`, `ValidacaoException`, `RegraDeNegocioException`, `ConflictException`.
