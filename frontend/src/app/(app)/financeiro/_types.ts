export type TipoTransacao = 'ENTRADA' | 'SAIDA'
export type CategoriaTransacao =
  | 'MENSALIDADE'
  | 'DOACAO'
  | 'EVENTO'
  | 'MATERIAL'
  | 'TAXA'
  | 'OUTROS'

export type TransacaoItem = {
  id: string
  tipo: TipoTransacao
  categoria: CategoriaTransacao
  valor: number
  descricao: string
  data: string
  comprovante_url: string | null
  gestao_id: string | null
  registrado_por_id: string
  created_at: string
  updated_at: string
}

export type RegistrarTransacaoPayload = {
  tipo: TipoTransacao
  categoria: CategoriaTransacao
  valor: string
  descricao: string
  data: string
  comprovante_url?: string
}

export type EditarTransacaoPayload = {
  categoria?: CategoriaTransacao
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
