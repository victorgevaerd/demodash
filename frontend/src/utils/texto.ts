/**
 * Normaliza uma string para comparação "ignora acentos": remove diacríticos
 * (acentos, til, cedilha, etc.) e converte para minúsculas.
 *
 * Ex.: `normalizarTexto('Doação')` -> `'doacao'`, permitindo que buscas como
 * "cao" encontrem "Doação".
 */
export function normalizarTexto(texto: string): string {
  return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase()
}
