/** Tipo wire — campos snake_case conforme Jackson SNAKE_CASE global */
export type ItemChamadaEvento = {
  membro_id: string
  membro_nome: string
  /** null = ainda não marcado; true = presente; false = ausente */
  presente: boolean | null
}

export type ItemPresencaPayload = {
  membro_id: string
  presente: boolean
}

export type RegistrarPresencasPayload = {
  presencas: ItemPresencaPayload[]
}
