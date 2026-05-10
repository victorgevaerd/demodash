/**
 * Valida e retorna um caminho seguro para redirect interno.
 *
 * Proteção contra open redirect: aceita apenas caminhos que comecem com "/"
 * mas NÃO com "//". Paths iniciados com "//" são interpretados como URLs
 * protocol-relative (ex.: "//evil.com") e redirecionariam para domínio externo.
 */
export function safeRedirectPath(path: string | null | undefined, fallback = '/'): string {
  return typeof path === 'string' && path.startsWith('/') && !path.startsWith('//')
    ? path
    : fallback
}

// Nome canônico do query param que carrega o destino de redirect pós-auth.
export const REDIRECT_PARAM = 'para' as const

/**
 * Constrói uma URL de redirect com o param `para` sanitizado.
 * Aplica safeRedirectPath em `dest` antes de encodar — defesa-em-profundidade
 * mesmo quando o chamador já confia na origem de `dest`.
 */
export function buildRedirectUrl(base: string, dest?: string | null): string {
  const safe = safeRedirectPath(dest)
  return `${base}?${REDIRECT_PARAM}=${encodeURIComponent(safe)}`
}

/**
 * Lê o param de redirect do objeto de searchParams (URLSearchParams ou shape { get }).
 * Retorna o caminho validado por safeRedirectPath.
 */
export function readRedirectParam(
  searchParams: URLSearchParams | { get: (k: string) => string | null },
  fallback = '/'
): string {
  return safeRedirectPath(searchParams.get(REDIRECT_PARAM), fallback)
}
