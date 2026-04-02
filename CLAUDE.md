# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

DeMoDash is a management application for a DeMolay Chapter. It is a monorepo with a Spring Boot (Kotlin) backend and a Next.js (TypeScript) frontend.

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

### Backend — Clean / Hexagonal Architecture

```
backend/src/main/kotlin/com/demodash/backend/
├── modules/           # Feature modules, each with:
│   ├── application/   # Use cases (business logic)
│   ├── domain/        # Entities, repository interfaces (ports)
│   └── infrastructure/
│       ├── persistence/  # JPA entities, repository implementations (adapters)
│       ├── security/     # UserDetailsService, etc.
│       └── web/          # REST controllers, request/response DTOs
├── common/            # Cross-cutting: exceptions, GlobalExceptionHandler, shared DTOs
├── config/            # Spring Security, QueryDSL, Clock, AppEnvProperties
└── DeMoDashBackendApplication.kt
```

Current modules: `auth`, `usuario` (users), `status` (system health).

**Key conventions:**
- Repository interfaces live in `domain/` and are implemented in `infrastructure/persistence/`
- Use cases in `application/` depend only on domain interfaces (never on JPA directly)
- MapStruct is used for entity ↔ DTO mapping
- QueryDSL for type-safe queries
- Argon2 (Bouncy Castle) for password hashing
- Liquibase manages DB schema (`src/main/resources/db/changelog/`)
- Spring Sessions backed by JDBC (2-hour timeout, HttpOnly + SameSite=None cookies)
- Spring profiles: `dev` (default local) and `prod`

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
- Data fetching uses SWR for client-side and React Server Components for server-side
- Zod for runtime validation and typed schemas
- In dev mode only, `next.config.mts` rewrites `/api/*` to `$SERVER_API_URL` (defaults to `http://localhost:8080`); in production no rewrite is applied by Next.js
- MUI + Tailwind CSS coexist; brand colors are defined in `tailwind.config.ts`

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

| Layer    | Platform  | Details                                                    |
|----------|-----------|------------------------------------------------------------|
| Frontend | Vercel    | Auto-deploy on push; root domain `demodash.com.br`        |
| Backend  | Render    | Auto-deploy via `backend/Dockerfile`; `api.demodash.com.br` |
| Database | Supabase  | PostgreSQL (prod + staging environments)                   |
| DNS      | Vercel    | Nameservers; CNAME for `api` subdomain pointing to Render  |

The Next.js rewrite (`/api/*` → backend) applies **only in development**. No `vercel.json` proxy exists in production.

## Planned Features (Open Issues)

These issues define upcoming work — follow their design decisions when implementing:

- **#24 — Authentication** (in progress on branch `authentication`): `POST /auth/login`, session in PostgreSQL via JDBC, session token in cookie.
- **#25 — Email Service**: `@Async` `EmailService` using `JavaMailSender`; MailCatcher Docker container for dev; text/plain only (no HTML templates).
- **#26 — Authorization (RBAC)**: Custom `Role` and `Permission` entities with Many-to-Many to `Usuario`; `@PreAuthorize` on controllers/services; `@EnableGlobalMethodSecurity(prePostEnabled = true)`; Admin creates user accounts (no self-registration). Permissions follow the pattern `RECURSO:ACAO` (e.g., `EVENTO:CRIAR`, `USUARIO:LISTAR`).

## Git Conventions

Conventional Commits are enforced by CommitLint + Husky. Use `npm run commit` in `/frontend` for an interactive prompt, or write commits manually following the format: `type(scope): message`.
