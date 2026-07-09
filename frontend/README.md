# DeMoDash — Frontend

Interface web do DeMoDash, construída com **Next.js (App Router)** em
**TypeScript**. Consome a API do backend Spring Boot.

> Para uma visão geral do projeto e o setup completo do monorepo, veja o
> [README raiz](../README.md).

## Stack

- **Next.js 16** (App Router, Turbopack) + **React 19**
- **TypeScript**
- **MUI 7** e **Tailwind CSS** (coexistem; cores da marca em
  `tailwind.config.ts`)
- **SWR** para data fetching no cliente
- **Zod** para validação em runtime e schemas tipados
- **Jest** para testes

## Pré-requisitos

- **Node.js `>=24 <25`** e **npm `>=11.10`** (definidos em `engines` no
  `package.json`)
- Backend rodando em `http://localhost:8080` (ou ajuste `SERVER_API_URL` — veja
  abaixo)

## Rodando

```bash
npm ci
npm run dev
```

A aplicação sobe em [http://localhost:3000](http://localhost:3000) com hot
reload (Turbopack).

### Comunicação com o backend

Em **desenvolvimento**, o `next.config.mts` reescreve `/api/*` para o backend,
cujo endereço vem da variável `SERVER_API_URL` (padrão `http://localhost:8080`,
definido em `.env.development`). Em produção esse rewrite **não** é aplicado — o
frontend conversa com a API através das server actions do Next.js.

Para apontar para outro backend em dev, defina `SERVER_API_URL` no seu ambiente.

## Scripts

| Comando                       | Descrição                                             |
| ----------------------------- | ----------------------------------------------------- |
| `npm run dev`                 | Servidor de desenvolvimento (Turbopack)               |
| `npm run build`               | Build de produção                                     |
| `npm run start`               | Sobe o build de produção                              |
| `npm test`                    | Testes Jest (`runInBand`, `verbose`)                  |
| `npm run test:watch`          | Jest em modo watch                                    |
| `npm run lint:eslint:check`   | ESLint (zero warnings permitidos)                     |
| `npm run lint:eslint:fix`     | ESLint com autofix                                    |
| `npm run lint:prettier:check` | Verifica formatação (Prettier)                        |
| `npm run lint:prettier:fix`   | Formata com Prettier                                  |
| `npm run commit`              | Commit interativo (Commitizen / Conventional Commits) |

## Estrutura de pastas

```
src/
├── app/
│   ├── (app)/            # Grupo de rotas protegidas (layout autenticado)
│   │   ├── _components/   # Componentes específicos do dashboard
│   │   └── page.tsx
│   ├── login/            # Página pública de autenticação
│   ├── status/           # Dashboard de status do sistema
│   └── layout.tsx        # Layout raiz
├── components/
│   ├── app/              # Componentes de uso amplo (Logo, etc.)
│   └── ui/               # Primitivos de UI (inputs, botões)
├── lib/api/              # Cliente HTTP, erros tipados, abstração de controllers
└── utils/               # Formatadores, fetchers, helpers de erro
```

## Convenções

- **Co-location:** código local de uma rota (componentes, hooks, actions) fica
  na própria pasta da rota com prefixo `_` (ex.: `_components/`, `_hooks/`,
  `_actions.ts`).
- **Testes:** ficam em pastas `__tests__/` dentro da pasta da rota — atende à
  regra de pasta privada (`_`) e à convenção oficial do Jest/Next.js ao mesmo
  tempo.
- **Data fetching:** SWR no cliente e React Server Components no servidor.
- **Validação:** Zod para schemas e validação em runtime.
- **Erros da API:** o tipo `ApiError` em `src/lib/api/` espelha o padrão de erro
  do backend.
- **Commits:** Conventional Commits em pt-BR — use `npm run commit`.
