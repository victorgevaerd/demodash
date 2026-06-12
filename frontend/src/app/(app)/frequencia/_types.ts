/** Tipo wire — campos snake_case conforme Jackson SNAKE_CASE global */
export type ItemHistoricoFrequencia = {
  evento_id: string
  evento_titulo: string
  evento_data_inicio: string
  presente: boolean
}

export type HistoricoFrequenciaMembro = {
  membro_id: string
  membro_nome: string
  total_registros: number
  total_presencas: number
  percentual: number
  historico: ItemHistoricoFrequencia[]
}

export type ResumoFrequenciaMembro = {
  membro_id: string
  membro_nome: string
  total_registros: number
  total_presencas: number
  percentual: number
}

export type PageResponse<T> = {
  content: T[]
  total_elements: number
  total_pages: number
  number: number
  size: number
}
