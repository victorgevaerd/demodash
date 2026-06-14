/**
 * Formata um Date como string "YYYY-MM-DD" usando a data **local** do cliente
 * (getFullYear/getMonth/getDate), sem conversão de fuso.
 *
 * Use em vez de `new Date().toISOString().split('T')[0]`, que retorna a data UTC
 * e pode produzir "amanhã" para usuários em fusos adiantados em relação a UTC.
 */
export function formatarDataLocal(date: Date): string {
  const yyyy = String(date.getFullYear())
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd}`
}

/**
 * Converte uma string "YYYY-MM-DD" para `Date` na data **local** do cliente
 * (sem conversão de fuso). Inverso de `formatarDataLocal`.
 *
 * Use em vez de `new Date('YYYY-MM-DD')`, que o JS interpreta como UTC
 * meia-noite e pode exibir "ontem" para usuários em fusos atrasados em
 * relação a UTC. Retorna `null` para valores vazios ou em formato inválido.
 */
export function parseDataLocal(value: string): Date | null {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return null
  const [year, month, day] = value.split('-').map(Number)
  return new Date(year, month - 1, day)
}

/**
 * Formata uma string de data no formato "YYYY-MM-DD" para "DD/MM/YYYY".
 * Retorna "—" para valores nulos/undefined/vazios.
 *
 * @param iso String de data no formato ISO "YYYY-MM-DD" (ex: "2000-01-15")
 * @returns Data no formato "DD/MM/YYYY" (ex: "15/01/2000") ou "—"
 */
export function formatDate(iso: string | null | undefined): string {
  if (!iso) return '—'
  const [year, month, day] = iso.split('-')
  return `${day}/${month}/${year}`
}

/** Formata um valor numérico como moeda BRL (ex.: "R$ 1.234,56") */
export function formatarMoeda(valor: number): string {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor)
}

/**
 * Aplica a máscara monetária "preenche da direita" a uma string bruta de input:
 * extrai apenas os dígitos (ignorando "R$", separadores, etc.) e os interpreta
 * como centavos, retornando o valor decimal correspondente (ex.: "1234" -> "12.34",
 * "R$ 1.234,56" -> "1234.56"). Zeros à esquerda sem efeito são descartados.
 * Retorna "" se não houver nenhum dígito.
 */
export function aplicarMascaraMonetaria(raw: string): string {
  const digitos = raw.replace(/\D/g, '').replace(/^0+(?=\d)/, '')
  if (digitos === '') return ''
  return (parseInt(digitos, 10) / 100).toFixed(2)
}

/**
 * Formata uma string de data ISO ou um objeto Date para o padrão "pt-BR"
 * com data e hora.
 * * @param date A string de data (ISO 8601) ou objeto Date.
 * @returns A data formatada (ex: "29 de outubro de 2025 às 14:30:15") ou "Data inválida".
 */
export const formatDateTime = (date: string | Date): string => {
  try {
    const dateObj = typeof date === 'string' ? new Date(date) : date

    // Verifica se a data é válida
    if (Number.isNaN(dateObj.getTime())) {
      throw new TypeError('Data inválida')
    }

    return new Intl.DateTimeFormat('pt-BR', {
      dateStyle: 'long',
      timeStyle: 'medium',
    }).format(dateObj)
  } catch (e) {
    console.error('Erro ao formatar data:', e)
    return 'Data inválida'
  }
}
