export type TipoTransacao = 'ENTRADA' | 'SAIDA'

export type CategoriaFinanceira = {
  id: string
  nome: string
  tipo: TipoTransacao
  descricao?: string | null
}

export type TransacaoItem = {
  id: string
  tipo: TipoTransacao
  categoria_id: string
  categoria_nome: string
  valor: number
  descricao: string
  data: string
  comprovante_url: string | null
  registrado_por_id: string
  created_at: string
  updated_at: string
}

export type RegistrarTransacaoPayload = {
  tipo: TipoTransacao
  categoria_id: string
  valor: string
  descricao: string
  data: string
  comprovante_url?: string
}

export type EditarTransacaoPayload = {
  categoria_id?: string
  valor?: string
  descricao?: string
  data?: string
  comprovante_url?: string
}

export type PageResponse<T> = {
  content: T[]
  total_elements: number
  total_pages: number
  number: number
  size: number
}

export type Granularidade = 'DIA' | 'MES'

export type ResumoFinanceiroItem = {
  saldo_acumulado: number
  total_receitas: number
  total_despesas: number
}

export type TotalPorCategoriaItem = {
  categoria_id: string
  categoria_nome: string
  total: number
}

export type PontoSerieItem = {
  periodo: string
  total: number
}

export type TotalMensalItem = {
  mes: string
  total_receitas: number
  total_despesas: number
}
