/**
 * Utilitários de calendário — funções puras, sem efeitos colaterais.
 * Usadas pela grade mensal e testadas unitariamente.
 */

/** Formata um Date como "YYYY-MM-DD" (local, sem conversão de fuso) */
export function formatarDataLocal(date: Date): string {
  const yyyy = String(date.getFullYear())
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd}`
}

/** Retorna "YYYY-MM-DD" do primeiro dia do mês */
export function primeiroDiaDoMes(ano: number, mes: number): string {
  return formatarDataLocal(new Date(ano, mes, 1))
}

/** Retorna "YYYY-MM-DD" do último dia do mês */
export function ultimoDiaDoMes(ano: number, mes: number): string {
  return formatarDataLocal(new Date(ano, mes + 1, 0))
}

/** Número de dias no mês (ex.: fev/2024 = 29) */
export function diasNoMes(ano: number, mes: number): number {
  return new Date(ano, mes + 1, 0).getDate()
}

/**
 * Offset do primeiro dia da semana (0=dom, 1=seg, …, 6=sáb).
 * Usado para preencher células vazias antes do dia 1 na grade.
 */
export function offsetPrimeiroDia(ano: number, mes: number): number {
  return new Date(ano, mes, 1).getDay()
}

/**
 * Chave de dia local extraída de um timestamp ISO ("data_inicio") do evento.
 * Interpreta o ISO como instante UTC e converte para data local do browser.
 * Ex.: "2026-06-15T10:00:00Z" → "2026-06-15" (em UTC-3 = "2026-06-15 07:00")
 *
 * Limitação conhecida: eventos agendados entre meia-noite UTC e meia-noite local
 * (ex.: 00:00–02:59 UTC em UTC-3) aparecem no dia anterior na grade, mas são
 * retornados pelo backend no mês correto (filtro por DATA_INICIO ≥ meia-noite UTC).
 * Para o calendário do capítulo isso é aceitável: eventos raramente ocorrem nesse intervalo.
 */
export function chaveDiaLocal(isoInstant: string): string {
  return formatarDataLocal(new Date(isoInstant))
}

/**
 * Agrupa eventos por dia local ("YYYY-MM-DD" no fuso do cliente).
 * Retorna um Map<chaveDia, EventoItem[]>.
 */
export function agruparPorDia<T extends { data_inicio: string }>(eventos: T[]): Map<string, T[]> {
  const map = new Map<string, T[]>()
  for (const evento of eventos) {
    const chave = chaveDiaLocal(evento.data_inicio)
    const lista = map.get(chave) ?? []
    lista.push(evento)
    map.set(chave, lista)
  }
  return map
}

/** Retorna o nome do mês em pt-BR (ex.: "junho") */
export function nomeMes(ano: number, mes: number): string {
  return new Date(ano, mes, 1).toLocaleDateString('pt-BR', { month: 'long' })
}

/** Rótulos dos dias da semana (dom–sáb) em pt-BR, iniciais maiúsculas */
export const CABECALHO_SEMANA = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']

/** Avança um mês (retorna novo {ano, mes}) */
export function proximoMes(ano: number, mes: number): { ano: number; mes: number } {
  if (mes === 11) return { ano: ano + 1, mes: 0 }
  return { ano, mes: mes + 1 }
}

/** Recua um mês (retorna novo {ano, mes}) */
export function mesAnterior(ano: number, mes: number): { ano: number; mes: number } {
  if (mes === 0) return { ano: ano - 1, mes: 11 }
  return { ano, mes: mes - 1 }
}
