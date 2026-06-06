# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

DeMoDash is a management application for a DeMolay Chapter. It is a monorepo with a Spring Boot (Kotlin) backend and a Next.js (TypeScript) frontend.

**Language:** The application domain, UI, entity names, field names, and user-facing messages are in **Brazilian Portuguese (pt-BR)**. Use Portuguese for domain identifiers (e.g., `Membro`, `Perfil`, `Sessao`, `Gestao`) and error messages.

## Domain Glossary

Key DeMolay-specific terms that map to system concepts:

| Term | Meaning in the system |
|---|---|
| Membro | A chapter member (user of the system) |
| Perfil | Access role (used for RBAC) |
| Sessão | A ritual or administrative meeting (recurring event) |
| Gestão | A leadership term/period (the current board's mandate) |
| Mestre Conselheiro | Chapter president (highest elected office) |
| 1º / 2º Conselheiro | Vice-president / Vice-VP |
| Ativo | Member status: age 12–20 (under 21), full voting rights |
| Sênior | Member status: age 21+, advisory role |

## Product Scope (Full Module Roadmap)

All modules defined in the original thesis. Implement new features in this context:

- **Autenticação** — login/logout, session cookie (issue #24, in progress)
- **Usuários** — system user accounts, admin-created only (no self-registration)
- **Autorização (RBAC)** — roles (`Perfil`) and permissions (`RECURSO:ACAO`) (issue #26)
- **Membros** — chapter member registry: create, edit, view, deactivate
- **Gestão Financeira** — financial transactions with entrada/saída categorization
- **Controle de Frequência** — member attendance tracking per session/event
- **Calendário** — chapter event creation and management
- **Transparência** — financial and frequency reports per gestão (leadership term)
- **Email Service** — async notifications via JavaMailSender (issue #25)

## Commands

### Backend (`/backend`)

```bash
# Start backend (requires .env file based on .env.example)
./mvnw spring-boot:run

# Run unit tests only
./mvnw test

# Run unit + integration tests (Testcontainers — requires Docker)
./mvnw verify

# Run ktlint check
./mvnw antrun:run@ktlint-check

# Run ktlint autofix
./mvnw antrun:run@ktlint-format
```

### Frontend (`/frontend`)

```bash
npm run dev          # Start dev server (Turbopack)
npm run build        # Production build
npm test             # Run Jest tests (runInBand, verbose)
npm run test:watch   # Jest watch mode
npm run lint:eslint:check    # ESLint (zero warnings allowed)
npm run lint:eslint:fix      # ESLint autofix
npm run lint:prettier:check  # Prettier check
npm run lint:prettier:fix    # Prettier autofix
npm run commit       # Interactive Commitizen commit
```

### Database (Docker)

```bash
# Start PostgreSQL
docker compose up -d

# The compose.yaml at the repo root starts PostgreSQL 17
# Default: user=local_user, password=local_password, db=local_db, port=5432
```

## Architecture

### Backend — Hexagonal Architecture (Ports & Adapters) with Vertical Slicing

```
backend/src/main/kotlin/com/demodash/backend/
├── modules/           # Feature modules (vertical slices), each with:
│   ├── application/
│   │   ├── port/      # Inbound ports — use case interfaces (called by controllers)
│   │   └── impl/      # Use case implementations
│   ├── domain/
│   │   ├── model/     # Entities and value objects
│   │   └── port/      # Outbound ports — repository and service interfaces
│   └── infrastructure/
│       ├── persistence/  # JPA entities, repository adapters
│       ├── security/     # UserDetailsService, etc.
│       ├── web/          # REST controllers, DTOs, mappers
│       └── mail/         # Email adapters (email module only)
├── common/            # Cross-cutting: exceptions, GlobalExceptionHandler, shared DTOs
├── config/            # Cross-cutting Spring config, @ConfigurationProperties classes
└── DeMoDashBackendApplication.kt
```

Current modules: `auth`, `usuario` (users), `status` (system health), `email` (async email service).

**Key conventions:**
- `domain/port/` holds all outbound port interfaces (repositories, services). Implemented in `infrastructure/`.
- `application/port/` holds inbound port interfaces (use cases). Implemented in `application/impl/`.
- Use cases in `application/` depend only on `domain/` interfaces (never on JPA directly).
- Infrastructure adapters (`SmtpEmailSender`, `UsuarioRepositoryImpl`) implement `domain/port/` interfaces. Wiring conventions:
  - Adapters em `infrastructure/persistence/` usam `@Repository("nomeImpl")` direto.
  - Adapters em `infrastructure/security/` usam `@Service` (ex.: `UserDetailsServiceImpl`).
  - Use cases em `application/impl/` usam `@Service`.
  - Helpers de aplicação (resolvers, services internos) usam `@Component`.
  - `@Configuration/@Bean` é reservado para casos onde a wiring requer composição complexa ou plugagem de implementações condicionais (ex.: `EmailConfig` com SMTP vs Log adapter).
- Cross-cutting `@ConfigurationProperties` classes (`MailProperties`, `AppEnvProperties`, `SecurityProperties`) live in `config/`, not in modules.
- MapStruct is used for entity ↔ DTO mapping.
- QueryDSL for type-safe queries.
- Argon2 (Bouncy Castle) for password hashing.
- Liquibase manages DB schema (`src/main/resources/db/changelog/`).
- Spring Sessions backed by JDBC (2-hour timeout, HttpOnly + SameSite=None cookies).
- Spring profiles: `dev` (default local) and `prod`.

**Running integration tests:** annotated with `@IntegrationTest`, use Testcontainers (PostgreSQL) for real-DB tests. H2 is available for lightweight unit tests.

### Frontend — Next.js App Router

```
frontend/src/
├── app/
│   ├── (app)/         # Protected route group (authenticated layout)
│   │   ├── _components/   # Dashboard-specific components
│   │   └── page.tsx
│   ├── login/         # Public auth page
│   ├── status/        # System status dashboard
│   └── layout.tsx     # Root layout
├── components/
│   ├── app/           # App-wide components (Logo, etc.)
│   └── ui/            # Generic UI primitives (inputs, buttons)
├── lib/api/           # API client, typed errors, controller abstraction
└── utils/             # Formatters, fetchers, error helpers
```

**Key conventions:**
- Route-local code (components, hooks, actions) is co-located in the route folder with a `_` prefix (e.g., `_components/`, `_hooks/`, `_actions.ts`)
- Tests are co-located in `__tests__/` folders within the route folder. `__tests__` starts with `_` so satisfies the private-folder rule AND is the Jest/Next.js official convention — both rules are met simultaneously.
- Data fetching uses SWR for client-side and React Server Components for server-side
- Zod for runtime validation and typed schemas
- In dev mode only, `next.config.mts` rewrites `/api/*` to `$SERVER_API_URL` (defaults to `http://localhost:8080`); in production no rewrite is applied by Next.js
- MUI + Tailwind CSS coexist; brand colors are defined in `tailwind.config.ts`

## Security Controls (Authentication Module)

Controls implemented in the `authentication` branch (issue #24) and `authorization` branch (issue #26 PR1):

| Control | Where | Notes |
|---|---|---|
| Session fixation protection | `AuthController.login` + `AuthController.alterarSenha` | Invalidates session before persisting authenticated context; also rotates session on password change |
| `SessionCreationPolicy.IF_REQUIRED` | `SecurityConfig` | Prevents anonymous-request bloat in `TB_SESSIONS` |
| Argon2id parameters | `application.yml` | m=19456 KiB, t=2, p=1 — OWASP minimum. Tests use m=4096 for speed. |
| Timing attack mitigation | `SecurityConfig.daoAuthenticationProvider` | Spring Security 6 built-in `prepareTimingAttackProtection()` — executes a dummy Argon2 comparison for unknown emails |
| Rate limiting | `LoginRateLimitFilter` | Bucket4j in-memory (token-bucket); 5 attempts/60s per IP for `/v1/auth/login` and `PUT /v1/auth/alterar-senha`; 429 + `Retry-After` header. **Single-node only** — needs Redis/Hazelcast if the backend scales horizontally. |
| CSRF disabled (justified) | `SecurityConfig` | Safe because the browser never holds a `SESSION` cookie for `api.demodash.com.br` — Next.js server actions extract and re-store it as `session` on `demodash.com.br`. **⚠️ Re-enable if any direct browser→API flow is introduced (e.g. mobile, SDK).** |
| Cookie: `HttpOnly + Secure + SameSite=None` | `application.yml` + `application-dev.yml` | `Secure=false` only in dev |
| Open redirect protection | `utils/redirect.ts` | `para` param must start with `/` and not `//`; `buildRedirectUrl` sanitizes on write, `readRedirectParam` + `safeRedirectPath` on read |
| Bootstrap admin (`BootstrapAdminUsuarioRunner`) | `config/bootstrap/` | Idempotent `ApplicationRunner` creates superuser on first startup from `BOOTSTRAP_ADMIN_*` env vars. Fails fast if env vars are missing and no superuser exists. Never logs the password. |
| Mandatory password change (`ForcarAlteracaoSenhaFilter`) | `config/security/` | `OncePerRequestFilter` that returns 403 `SENHA_EXPIRADA` for any request when `UsuarioPrincipal.deveAlterarSenha=true`, except `PUT /v1/auth/alterar-senha`, `POST /v1/auth/logout`, `GET /v1/me`. |
| `Usuario.ativo` via `UserDetails.isEnabled()` | `UsuarioPrincipal` | When `ativo=false`, Spring Security's `DaoAuthenticationProvider` throws `DisabledException` → `GlobalExceptionHandler` returns 403 `ACCOUNT_RESTRICTED`. No custom filter needed. |
| Activation token | `modules/ativacao/` | SHA-256 hex hash stored; 48h TTL (`app.ativacao.token-ttl-horas`); rate-limited (10/60s per IP via `AtivacaoRateLimitFilter`); previous tokens invalidated on re-issue; all failure modes return unified `TOKEN_INVALIDO` 400 (prevents user enumeration). |
| Role assignment governance (`ValidarAtribuicaoRoleService`) | `modules/usuario/application/impl/` | Validates the **delta** (added ∪ removed roles) — not just the target set. Non-superusers cannot add **or remove** roles that carry `sistema=true` permissions. Three mutation points guarded: `CriarUsuarioService`, `GerenciarRolesUsuarioService`, `GerenciarUsuariosDoRoleService`. |
| `USUARIO:ATRIBUIR_ROLE` permission | `common/security/permissao/Permissao.kt` | Dedicated `sistema=true` permission separating role assignment from user CRUD. Gates `PUT /v1/usuarios/:username/roles` and `PUT /v1/roles/:id/usuarios`. On user creation, callers without this permission receive only the system default roles (payload ignored). |
| Auto-elevation guard (`AutoAtribuicaoRoleException`) | `GerenciarRolesUsuarioService`, `GerenciarUsuariosDoRoleService` | No caller (including superuser) can modify their own roles — separation of duties. Returns 403 `AUTO_ATRIBUICAO_ROLE_NEGADA`. |
| Default roles (`Role.padrao`) | `modules/role/` + `config/bootstrap/BootstrapRolesRunner.kt` | Roles marked `padrao=true` are pre-assigned when creating users without `USUARIO:ATRIBUIR_ROLE`. Invariants: ≥1 default must always exist; default roles cannot hold `sistema` permissions. `BootstrapRolesRunner` seeds "Membro" (empty permissions) on first start or when no default exists. |

## API Error Response Format

All backend errors follow this JSON standard (implemented via `GlobalExceptionHandler`):

```json
{
  "status_code": 400,
  "error_code": "NOME_DO_ERRO",
  "message": "O campo 'email' falhou na validação 'NotBlank'.",
  "user_action": "Por favor, verifique os campos destacados e tente novamente.",
  "details": [{ "field": "email", "message": "Formato inválido." }]
}
```

Custom exception hierarchy: `AppBaseException` → `RecursoNaoEncontradoException`, `ValidacaoException`, `RegraDeNegocioException`, `ConflictException`. Frontend mirrors this with the `ApiError` type in `src/lib/api/`.

## Deployment Infrastructure

| Layer    | Platform  | Production (`main`)                | Staging (`staging`)                       |
|----------|-----------|-------------------------------------|-------------------------------------------|
| Frontend | Vercel    | `demodash.com.br`                   | `staging.demodash.com.br`                 |
| Backend  | Render    | `api.demodash.com.br`               | `staging.api.demodash.com.br`             |
| Database | Supabase  | project `demodash`                  | project `demodash-staging`                |
| DNS      | Vercel    | Nameservers; CNAME `api` → Render   | CNAME `staging.api` → Render staging      |

Both backends deploy from `backend/Dockerfile`. Each Render service has its own `POSTGRES_*` env vars pointing to the corresponding Supabase project.

The Next.js rewrite (`/api/*` → backend) applies **only in development**. No `vercel.json` proxy exists in production.

## Database Schema Isolation

All application tables and Liquibase tracking tables live in a custom schema named **`demodash`**, not in `public`. This is enforced by:

- `DemodashSchemaCreator` bean (`config/DemodashSchemaConfig.kt`) — creates the schema via JDBC; `LiquibaseDependsOnSchemaCreatorPostProcessor` (same file) programmatically adds `@DependsOn("demodashSchemaCreator")` to the `liquibase` bean, guaranteeing ordering. The DB user needs `CREATE` privilege on the database.
- `spring.liquibase.default-schema: demodash` — app tables
- `spring.liquibase.liquibase-schema: demodash` — `TB_MIGRACAO` / `TB_MIGRACAO_TRAVA`
- `spring.jpa.properties.hibernate.default_schema: demodash` — JPA entities
- `spring.session.jdbc.table-name: demodash.TB_SESSIONS` (schema-qualified because Spring Session JDBC bypasses Hibernate)

The same overrides also live in `src/test/resources/application-integration-test.yml` so Testcontainers tests exercise the production schema layout.

**Why**: Supabase's PostgREST exposes only the `public` schema by default. Putting all tables in `demodash` makes them unreachable through `https://<project>.supabase.co/rest/v1/*`, even if the `anon_key` leaks. This is stronger than enabling RLS on `public` tables because it removes the attack surface entirely (there is no endpoint to probe) instead of relying on runtime policies. It also silences the `RLS Disabled in Public` and `Sensitive Columns Exposed` advisors, since they only scan `public`. New tables in future migrations automatically live in `demodash` — no annotation or config needed per table.

## Planned Features (Open Issues)

These issues define upcoming work — follow their design decisions when implementing:

- **#24 — Authentication** (closed): `POST /auth/login`, session in PostgreSQL via JDBC, session token in cookie.
- **#25 — Email Service** (implemented, branch `staging`): `EmailSender` port in `modules/email/domain/port/`, `SmtpEmailSender` and `LogEmailSender` adapters. Mailpit as mail catcher in `compose.yaml`. `MailProperties` in `config/`. Feature-gated via `app.mail.enabled`. Text/plain only.
- **#26 — Authorization (RBAC)** (in progress, branch `authorization`): Custom `Role` and `Permission` entities with Many-to-Many to `Usuario`; `@PreAuthorize` on controllers/services; Admin creates user accounts with activation email (no self-registration). Permissions follow `RECURSO:ACAO`. PRs: #48 (PR1 — roles/permissions), #49 (PR2 — assign roles to users), PR3 (current — Membro entity + activation flow) open/in-review on `feat/issue-26-pr3`.

## Git Conventions

Conventional Commits are enforced by CommitLint + Husky. Use `npm run commit` in `/frontend` for an interactive prompt, or write commits manually following the format: `type(scope): message`.

**Rules:**
- Message language: **Brazilian Portuguese** (e.g., `feat(auth): adiciona autenticação no backend`)
- Scope is optional but recommended for module-level changes
- Known types: `feat`, `fix`, `refactor`, `test`, `build`, `chore`, `docs`, `ci`
- Known scopes (use the closest match): `auth`, `usuario`, `role`, `email`, `membro`, `financeiro`, `frequencia`, `calendario`, `transparencia`, `status`, `security`, `errors/exceptions`, `config`, `deps`, `npm`, `mvn`

**Branch workflow:** Feature branches always target `staging` via PR (not `main`). Use `gh pr create --base staging`. The `main` branch is production-only and is updated by merging `staging` into it on release.

**Stacked PRs para features multi-fase:** features grandes (ex.: issue #26 RBAC) podem ser quebradas em múltiplas PRs que mergeiam em uma branch de integração intermediária (ex.: `authorization`), nomeada após a feature. A branch de integração é mergeada em `staging` apenas quando todas as PRs componentes estão concluídas. Naming: `authorization`, `nome-da-feature` — sem prefixo `feat/`. As PRs componentes seguem o padrão `feat/issue-N-prX` e usam `--base <branch-de-integracao>`.

## Cross-stack constants (single source of truth)

Para constantes/enums compartilhados entre backend (Kotlin) e frontend (TypeScript):

**Tier atual (1 caso): `Permissao`** — enum Kotlin é a fonte. Codegen Maven `exec:java`:
- Gerar: `./mvnw exec:java@gen-permissions-ts` (manual, após editar enum)
- Checar drift: executado automaticamente em `verify` via `exec:java@check-permissions-ts`
- Frontend importa de `frontend/src/lib/auth/permissions.generated.ts` (não editar à mão)
- DB seed: `PermissionsBootstrapRunner` (idempotente, lê do enum, roda no startup)

**Quando promover para Tier 2 (framework genérico):** ao introduzir o 2º enum cross-stack
(StatusMembro, TipoTransacao, etc.), refatorar para annotation `@SharedWithFrontend(path)`
+ um único generator que descobre todos os tipos anotados via reflection ou KSP.

**Quando ir para Tier 3 (OpenAPI):** quando shapes de DTO começarem a duplicar muito.
springdoc-openapi + openapi-typescript geram tipos completos a partir do spec.

## Frontend URL Resolution

The backend builds activation email links using a static `APP_FRONTEND_BASE_URL` env var:

- `AppFrontendProperties` (`config/AppFrontendProperties.kt`): `@ConfigurationProperties("app.frontend")`, field `baseUrl` validated `@NotBlank` — fails fast on startup if missing.
- `application-dev.yml` default: `http://localhost:3000`; integration tests: `http://localhost:3000` (fixed in `application-integration-test.yml`); prod/staging: set via Render env vars.
- `MontarEmailAtivacaoService` uses `properties.baseUrl.trimEnd('/') + "/ativar?token=" + tokenClaro`.

**Why not Origin header or Vercel preview URLs:** environments are fixed (prod/staging/local), no spoofing risk, no preview-URL support needed. Fail-fast `@NotBlank` ensures the URL is always configured.
