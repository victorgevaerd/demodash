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
