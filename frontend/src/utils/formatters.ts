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
