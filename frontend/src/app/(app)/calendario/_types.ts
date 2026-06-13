export type TipoEvento = 'SESSAO' | 'REUNIAO' | 'SOCIAL' | 'EXTERNO' | 'OUTRO'

export const TIPO_EVENTO_LABELS: Record<TipoEvento, string> = {
  SESSAO: 'Sessão',
  REUNIAO: 'Reunião',
  SOCIAL: 'Social',
  EXTERNO: 'Externo',
  OUTRO: 'Outro',
}

export const TIPO_EVENTO_OPCOES: { value: TipoEvento; label: string }[] = [
  { value: 'SESSAO', label: 'Sessão' },
  { value: 'REUNIAO', label: 'Reunião' },
  { value: 'SOCIAL', label: 'Social' },
  { value: 'EXTERNO', label: 'Externo' },
  { value: 'OUTRO', label: 'Outro' },
]

/** Resumo de membro para seletor de participantes */
export type MembroResumo = {
  id: string
  nome: string
}

/** Tipo wire — campos snake_case conforme Jackson SNAKE_CASE global */
export type EventoItem = {
  id: string
  titulo: string
  descricao: string | null
  tipo: TipoEvento
  data_inicio: string
  data_fim: string | null
  dia_inteiro: boolean
  local: string | null
  gestao_id: string | null
  criado_por_id: string
  participantes_ids: string[]
  created_at: string
  updated_at: string
}

/** Payload camelCase — input do formulário, convertido p/ snake_case antes de enviar */
export type EventoPayload = {
  titulo: string
  descricao: string | null
  tipo: TipoEvento
  dataInicio: string
  dataFim: string | null
  diaInteiro: boolean
  local: string | null
  gestaoId: string | null
  participantesIds: string[]
}

export type PageResponse<T> = {
  content: T[]
  total_elements: number
  total_pages: number
  number: number
  size: number
}
