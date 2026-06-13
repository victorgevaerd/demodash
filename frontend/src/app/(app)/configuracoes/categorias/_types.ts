export type TipoTransacao = 'ENTRADA' | 'SAIDA'

export type CategoriaItem = {
  id: string
  nome: string
  tipo: TipoTransacao
  descricao: string | null
  created_at: string
  updated_at: string
}

export type CategoriaPayload = {
  nome: string
  descricao: string | null
}

export type CriarCategoriaPayload = CategoriaPayload & {
  tipo: TipoTransacao
}
