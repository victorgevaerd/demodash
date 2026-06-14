/**
 * Monta uma query string a partir de um objeto de parâmetros, omitindo
 * entradas `undefined`, `null` ou string vazia. Retorna `''` (sem `?`)
 * quando não há parâmetros válidos.
 */
export function buildQueryString(
  params: Record<string, string | number | boolean | undefined | null>
) {
  const entries = Object.entries(params).filter(
    ([, v]) => v !== undefined && v !== null && v !== ''
  )
  if (entries.length === 0) return ''
  return '?' + entries.map(([k, v]) => `${k}=${encodeURIComponent(String(v))}`).join('&')
}
