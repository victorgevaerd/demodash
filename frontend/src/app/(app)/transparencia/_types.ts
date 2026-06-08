export type CategoriaTransacao =
  | 'MENSALIDADE'
  | 'DOACAO'
  | 'EVENTO'
  | 'MATERIAL'
  | 'TAXA'
  | 'OUTROS'

export type TotalPorCategoria = {
  categoria: CategoriaTransacao
  total: number
}

export type TotalMensal = {
  /** Formato "yyyy-MM", ex.: "2026-03" */
  mes: string
  entradas: number
  saidas: number
}

export type ResumoFinanceiro = {
  totalEntradas: number
  totalSaidas: number
  saldo: number
  porCategoria: TotalPorCategoria[]
  serieMensal: TotalMensal[]
}

export type ResumoFinanceiroFiltros = {
  dataInicio?: string
  dataFim?: string
  tipo?: string
  categoria?: string
}
