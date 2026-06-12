/**
 * Utilitários do módulo financeiro — funções puras, sem efeitos colaterais.
 * Usadas pelo dashboard e pela tabela de transações, e testadas unitariamente.
 */

import type { CategoriaTransacao, TotalPorCategoriaItem } from './_types'

export const CATEGORIA_LABELS: Record<CategoriaTransacao, string> = {
  MENSALIDADE: 'Mensalidade',
  DOACAO: 'Doação',
  EVENTO: 'Evento',
  MATERIAL: 'Material',
  TAXA: 'Taxa',
  OUTROS: 'Outros',
}

/** Cores claras e distintas para o gráfico de despesas (evitar tons escuros sobre o surface). */
export const CHART_CORES = ['#3FA697', '#E0B050', '#6B8FBF', '#D17BA6', '#8FB85B']
export const COR_OUTRAS = '#9AA5B1'

export type SegmentoDespesa = { id: string; label: string; total: number; cor: string }

/**
 * Converte os totais por categoria em segmentos para o gráfico de despesas.
 * Ignora categorias sem gasto, ordena por total desc. e limita a 5 fatias:
 * acima disso, as categorias menores são agrupadas em "Outras categorias".
 */
export function agruparDespesasParaGrafico(totais: TotalPorCategoriaItem[]): SegmentoDespesa[] {
  const positivos = totais.filter(t => t.total > 0).sort((a, b) => b.total - a.total)

  if (positivos.length <= 5) {
    return positivos.map((t, i) => ({
      id: t.categoria,
      label: CATEGORIA_LABELS[t.categoria],
      total: t.total,
      cor: CHART_CORES[i],
    }))
  }

  const principais = positivos.slice(0, 4).map((t, i) => ({
    id: t.categoria,
    label: CATEGORIA_LABELS[t.categoria],
    total: t.total,
    cor: CHART_CORES[i],
  }))
  const totalOutras = positivos.slice(4).reduce((acc, t) => acc + t.total, 0)
  return [
    ...principais,
    { id: 'OUTRAS', label: 'Outras categorias', total: totalOutras, cor: COR_OUTRAS },
  ]
}

/** Formata um valor numérico como moeda BRL (ex.: "R$ 1.234,56") */
export function formatarValor(valor: number): string {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor)
}

/** Formata "YYYY-MM-DD" como data pt-BR (ex.: "10/06/2026") */
export function formatarData(data: string): string {
  return new Date(`${data}T12:00:00`).toLocaleDateString('pt-BR')
}

/** Formata um timestamp ISO como data e hora pt-BR (ex.: "10/06/2026, 14:32") */
export function formatarDataHora(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}

const REGEX_MES = /^\d{4}-(0[1-9]|1[0-2])$/

/** Mês atual no formato "YYYY-MM" (fuso local) */
export function mesAtual(): string {
  const hoje = new Date()
  const ano = String(hoje.getFullYear())
  const mes = String(hoje.getMonth() + 1).padStart(2, '0')
  return `${ano}-${mes}`
}

/** Valida "YYYY-MM"; retorna o mês atual se inválido ou ausente */
export function mesValidoOuAtual(mes: string | undefined): string {
  if (mes && REGEX_MES.test(mes)) return mes
  return mesAtual()
}

/** Converte "YYYY-MM" no intervalo {inicio, fim} ("YYYY-MM-DD") do mês */
export function intervaloDoMes(mes: string): { inicio: string; fim: string } {
  const [ano, mesNumero] = mes.split('-').map(Number)
  const inicio = `${mes}-01`
  const ultimoDia = new Date(ano, mesNumero, 0).getDate()
  const fim = `${mes}-${String(ultimoDia).padStart(2, '0')}`
  return { inicio, fim }
}

/**
 * Formata "YYYY-MM" como rótulo pt-BR.
 * Ano atual: nome do mês capitalizado ("Junho").
 * Outros anos: mês abreviado + ano ("jun. 2025").
 */
export function formatarMesLabel(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  const data = new Date(ano, mesNumero - 1, 1)
  if (ano === new Date().getFullYear()) {
    const nome = data.toLocaleDateString('pt-BR', { month: 'long' })
    return nome.charAt(0).toUpperCase() + nome.slice(1)
  }
  return `${data.toLocaleDateString('pt-BR', { month: 'short' })} ${String(ano)}`
}

/** Avança um mês a partir de "YYYY-MM" */
export function proximoMes(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  if (mesNumero === 12) return `${String(ano + 1)}-01`
  return `${String(ano)}-${String(mesNumero + 1).padStart(2, '0')}`
}

/** Recua um mês a partir de "YYYY-MM" */
export function mesAnterior(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  if (mesNumero === 1) return `${String(ano - 1)}-12`
  return `${String(ano)}-${String(mesNumero - 1).padStart(2, '0')}`
}
